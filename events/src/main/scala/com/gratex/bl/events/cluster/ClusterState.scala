package com.gratex.bl.events.cluster

import com.gratex.bl.events.EventSystem.Trace
import com.gratex.bl.events.async.{AsyncService, GetRunning, GetRunningId, RunningIds, RunningNodes}
import com.gratex.bl.events.{AkkaQuartzService, AkkaRole, EventSystem}
import com.gratex.bl.events.handler.scheduler.EventScheduler
import com.gratex.bl.events.log.{LoggedActor, StopActorPhase}
import com.gratex.bl.events.quartz.Quartz
import com.gratex.bl.events.ranges.WorkRequestCoordinator
import com.gratex.bl.events.{AkkaRole, EventSystem}
import com.gratex.bl.interfaces.events.{ClusterElection, TickListener}
import com.gratex.bl.interfaces.monitoring.VersionLookup
import com.gratex.bl.scope.ExecutionScopeRunnable
import org.apache.pekko.actor.{Address, Props}
import org.apache.pekko.cluster.{Cluster, Member, MemberStatus}
import org.slf4j.LoggerFactory

import java.util.Random
import scala.collection.mutable
import scala.util.control.NonFatal

object ClusterState{
  val name = "state"

  case object Ack

  /** cluster clock */
  case object Tick
  case class SetTick(millisecond:Long)

  @volatile
  var versionLookup:Option[VersionLookup] = None

  def setVersionLookup(l:VersionLookup):Unit={
    versionLookup = Some(l)
  }

  case class AskVersion(server:Address)
  case class Version(node:Address, version:String)

  @volatile
  var tickListeners:List[TickListener] = Nil

  def setTickListeners(l : java.util.List[TickListener]):Unit={
    import scala.jdk.CollectionConverters.*
    tickListeners = if(l == null || l.isEmpty) Nil else l.asScala.toList
  }

  @volatile
  var clusterElection: Option[ClusterElection] = None

  def setClusterElection(e:ClusterElection):Unit={
    clusterElection = Some(e)
  }

  case class GetAkkaRole(a:Address)
  case class SetAkkaRole(r:AkkaRole, a:Address)

  case object Members
  case class Members(members: Array[Address], self:Address)

  case class RunJob(id:String, uuid:String)
  case class RunJobAsync(id:String, uuid:String)
  case class RunJobDone(uuid:String, error:String)

  case class RunAsync(id:String, params:Serializable)
  case class ExecuteAsync(id:String, params:Serializable)

  case class AskOnNode(id:String, params:Serializable)

  case class StopAll(handler:String)
  case class DoStop(handler:String)

  /** leave cluster */
  case object Leave

  case class Create(cls: String, self:Address)

  case class Created(adr:String, self:Address)

  case object Debug
  case class DebugInfo(master: Boolean, members: Array[Address], state: Map[Address, AkkaRole])
}

class ClusterState extends LoggedActor{
  private val logger = LoggerFactory.getLogger(getClass)

  import ClusterState.*

  val cluster = Cluster(context.system)

  val akkaRoles = mutable.Map[Address, AkkaRole]()

  def currentUp():Set[Member] = cluster.state.members.filter(_.status == MemberStatus.Up)

  def membersUp(tick:Boolean):(Set[Member], Set[Member]) = {
    val m = currentUp()

    val fm = m.filter{ n =>
      val nAdr = n.address
      val ar = akkaRoles.get(nAdr)
      if(ar.isDefined) ar.get == AkkaRole.server else {
        if(tick) clusterState(nAdr) ! GetAkkaRole(nAdr)
        false
      }
    }

    // clean
    for(n <- akkaRoles.keySet.toList if !m.exists(x => x.address == n)) akkaRoles -= n

    (m, fm)
  }

  var currentTime = System.currentTimeMillis()
  var isMaster = false

  override def preStart():Unit={
    super.preStart()
    akkaRoles.put(cluster.selfAddress, EventSystem.akkaRole)
    currentTime = System.currentTimeMillis()
    isMaster = false
  }

  //def refByName(m:Member, nm:String) = context.system.actorSelection(m.toString() + "/user/"+nm)

  var isDown = false

  def onTick():Unit = {
    if (EventSystem.workerPool.get.isShutdown || EventSystem.workerPool.get.isTerminated) {
      if(isDown) {
        EventSystem.starting = false
        EventSystem.closing = false
        EventSystem.close()
      }else{
        isDown = true
      }
    }
  }

  def notifyTick(millisecond:Long):Unit={
    val master = isMaster
    val tl = ClusterState.tickListeners


    EventSystem.workerPool.get.execute(new ExecutionScopeRunnable(){
      override protected def doRun(): Unit = {
        for (l <- tl) l.tick(millisecond, master)
      }
    })
  }

  var versions = Map.empty[Address,String]

  override def receive = traceReceive {
    case Version(adr, msg) =>
      versions += adr -> msg
      for (v <- ClusterState.versionLookup){
        val up = currentUp()
        import scala.jdk.CollectionConverters.*
        v.notifyVersion(up.map(_.address.toString).asJava, versions.map{ (k,v) =>
          (k.toString, v) 
        }.asJava)
      }

    case AskVersion(adr) =>
      val msg = ClusterState.versionLookup match {
        case Some(vl) => vl.getVersion
        case None => ""
      }

      sender() ! Version(adr, msg)

    case Tick =>
      onTick()

      val (actMembers, filteredMembers) = membersUp(true)
      if(filteredMembers.nonEmpty){
        val leader = cluster.state.leader
        val selfAdr = cluster.selfAddress
        if( leader.contains(selfAdr)  && clusterElection.forall(_.asMaster(filteredMembers.size)) ) {
          val t = System.currentTimeMillis()
          if (t > currentTime) {
            val newTime = SetTick(t)
            for (m <- filteredMembers if m.address != selfAdr){
              val r = clusterState(m.address)
              if(logger.isDebugEnabled) logger.debug("SetTick->"+r)
              r ! newTime
            }

            EventSystem.scheduler ! EventScheduler.Notify(actMembers.map(_.address).toList, filteredMembers.map(_.address).toList, selfAdr)

            if (isMaster){
              Quartz(false, t)
              try {
                for (m <- actMembers.map(_.address)) {
                  if (!versions.contains(m)) {
                    clusterState(m) ! AskVersion(m)
                  }
                }
              }catch {
                case e:Exception =>
                  logger.error("Error while asking version", e)
              }
            }else{
              isMaster = true
              Quartz(true, currentTime) // init cron with last cluster tick
            }

            currentTime = t

            notifyTick(t)
          }
        }else{
          isMaster = false
        }
      }

    case SetTick(millisecond:Long) =>
      if(logger.isDebugEnabled) logger.debug("SetTick:"+millisecond)
      Quartz(true, millisecond)
      currentTime = currentTime.max(millisecond)

      notifyTick(millisecond)

    case Members =>
      sender() ! Members(membersUp(false)._2.map(_.address).toArray, cluster.selfAddress)

    case GetAkkaRole(a) =>
      sender() ! SetAkkaRole(EventSystem.akkaRole, a)

    case Trace =>
      val m = membersUp(false)
      sender() ! Trace("members:"+m._1.mkString(", ")+"\nservers:"+m._2.mkString(", "))

    case SetAkkaRole(r, a) =>
      akkaRoles(a) = r

    case Create(cls, adr) =>
      val a = context.system.actorOf(Props(Class.forName(cls)))
      sender() ! Created(a.path.name, adr)

    case RunJob(id, uuid) =>
      val m = membersUp(false)
      if(m._2.isEmpty){
        Quartz.runAsync(id).whenComplete((_: Void, u: Throwable) => {
          Quartz.complete(uuid, u)
        })
      }else{
        val a = m._2.toArray
        val adr = a(rnd.nextInt(a.length))
        clusterState(adr.address) ! RunJobAsync(id, uuid)
      }

    case StopAll(handler:String) =>
      val s = DoStop(handler)

      val mm = membersUp(false)._2.map(_.address)
      for(m <- mm) {
        context.system.actorSelection(m.toString + "/user/" + ClusterState.name) ! s
      }

    case DoStop(handler:String) =>
      WorkRequestCoordinator.doStop(handler)

    case RunJobAsync(id, uuid) =>
      val snd = sender()

      Quartz.runAsync(id).whenComplete((_: Void, u: Throwable) => {
        snd ! RunJobDone(uuid, if (u == null) null else id + " " + uuid + " failed : " + u.getMessage)
      })

    case RunJobDone(uuid, error) =>
      Quartz.complete(uuid, if(error == null) null else new RuntimeException(error) )

    case RunAsync(id, p) =>
      val m = membersUp(false)
      if(m._2.isEmpty){
        Quartz.runAsync(id).whenComplete((_: Void, u: Throwable) => {
          AsyncService.execute(id, p)
        })
      }else{
        val a = m._2.toArray
        val adr = a(rnd.nextInt(a.length))
        clusterState(adr.address) ! ExecuteAsync(id, p)
      }

    case ExecuteAsync(id, p) =>
      AsyncService.execute(id, p)

    case AskOnNode(id, params) =>
      sender() ! AsyncService.doAsk(id, params)

    case GetRunning =>
      val up = membersUp(false)._2

      val mmbrs = for(i <- up) yield {
        clusterState(i.address)
      }

      sender() ! RunningNodes(mmbrs.toList)

    case GetRunningId =>
      try{
        import scala.jdk.CollectionConverters.*

        val runInfos = AkkaQuartzService.instance().running().asScala
        var ids = runInfos.map(_.id).toSet

        val asRunning = AsyncService.getRunningIds

        ids = ids ++ asRunning

        sender() ! RunningIds(false, ids)
      }catch {
        case NonFatal(e) =>
          sender() ! RunningIds(true, Set())
      }

    case Leave =>
      cluster.leave(cluster.selfAddress)

      val s = sender()
      cluster.registerOnMemberRemoved{
        s ! Ack
      }

    case Debug =>
      sender() ! DebugInfo(isMaster, membersUp(false)._2.map(_.address).toArray, akkaRoles.toMap)

    case StopActorPhase(sap) =>
      log.info(sap)
      sender() ! None

  }

  def clusterState(a:Address) = context.system.actorSelection(a.toString + "/user/"+ClusterState.name)


  val rnd = new Random()

}
