package com.gratex.bl.events.async

import org.apache.pekko.actor.Address
import org.apache.pekko.pattern.ask
import com.gratex.bl.events.cluster.ClusterState.{AskOnNode, Members, RunAsync}
import com.gratex.bl.events.quartz.Quartz.log
import com.gratex.bl.events.{AkkaQuartzService, AkkaRole, EventSystem}
import com.gratex.bl.interfaces.cron.{ExecuteAsync, OnNode}
import com.gratex.bl.scope.ExecutionScopeRunnable

import java.util.concurrent.{CompletableFuture, TimeUnit}
import scala.concurrent.{Await, Future}
import scala.util.{Failure, Success}
import org.apache.pekko.util.Timeout
import com.gratex.bl.events.cluster.ClusterState

import java.util
import scala.concurrent.duration.{Duration, DurationInt}
import scala.jdk.CollectionConverters.*
import scala.util.{Failure, Success}

object AsyncService {

  val jobList = new java.util.ArrayList[ExecuteAsync]()

  def add(s: ExecuteAsync):Unit = {
    //val id = s.batchId()
    //if(id == null) throw new NullPointerException("asyncId is null")
    jobList.synchronized {
      jobList.add(s)
    }
    //if(old != null) throw new IllegalStateException("duplicate id "+id)
  }

  def run(id:String, params:Serializable):CompletableFuture[Void] = {
    val cf = new CompletableFuture[Void]
    implicit val exe = EventSystem.workerPool.get
    Future {
      doRun(id, params)
    }.onComplete {
      case Success(_) =>
        cf.complete(null)
      case Failure(err) =>
        cf.completeExceptionally(err)
    }
    cf
  }

  private val runningIds = java.util.HashSet[String]()

  def getRunningIds: Set[String] = {
    runningIds.synchronized {
      runningIds.asScala.toSet
    }
  }

  def submit(id:String, params:Serializable):Unit = {
    var isRunning = false

    runningIds.synchronized{
      if(runningIds.contains(id)){
        isRunning = true
      }
    }

    if(!isRunning) {

      implicit val exe = EventSystem.workerPool.get


      import org.apache.pekko.pattern.ask
      implicit val timeout: Timeout = Timeout(1.minute)

      val members = EventSystem.state ? GetRunning

      Await.ready(members, timeout.duration)

      members.value.get.get match {
        case RunningNodes(nodes) =>
          if (nodes.isEmpty) {
            isRunning = true
          } else {
            val runningIds = for (n <- nodes) yield {
              n ? GetRunningId
            }

            val allIds = Future.sequence(runningIds)

            Await.ready(allIds, timeout.duration)

            allIds.value.get.get match {
              case l: List[Any] =>
                for (ids <- l) {
                  ids match {
                    case RunningIds(e, rid) =>
                      if (e) {
                        isRunning = true
                      } else {
                        if (rid.contains(id)) {
                          isRunning = true
                        }
                      }
                  }
                }
            }

          }

      }

    }

    if(isRunning){
      EventSystem.log.warn(s"Job $id is already running")
    }else {
      if (EventSystem.akkaRole == AkkaRole.server) {
        execute(id, params)
      } else {
        EventSystem.state ! RunAsync(id, params)
      }
    }

  }

  def doRun(id:String, params:Serializable):Unit = {

    val oa = jobList.synchronized{
      jobList.asScala.find{ i => i.internalBatchId(params) == id }
    }

    val a = oa.get
    if (a == null) throw new IllegalArgumentException(id + " not found")

    log.info(id + " started")

    runningIds.synchronized{
      runningIds.add(id)
    }
    try {

      new ExecutionScopeRunnable() {
        override protected def doRun(): Unit = {
          a.run(params)
        }
      }.run()

    }finally{
      runningIds.synchronized{
        runningIds.remove(id)
      }
    }
  }

  def execute(id:String, params:Serializable):Unit = {
    implicit val exe = EventSystem.workerPool.get
    Future{
      doRun(id, params)
    }.onComplete{
      case Success(_) =>
        log.info(id+" complete")
      case Failure(err) =>
        log.error(id+"=>"+err.getMessage, err)
    }

  }

  val asks = new java.util.concurrent.ConcurrentHashMap[String, OnNode]()

  def add(s: OnNode):Unit = {
    val id = s.id()
    if(id == null) throw new NullPointerException("id is null")
    val old = asks.put(id, s)
    if(old != null) throw new IllegalStateException("duplicate id "+id)
  }

  def doAsk(id:String, params:Serializable): Serializable = {
    asks.get(id).run(params)
  }

  def askAll(id:String, params:Serializable): java.util.ArrayList[Serializable] = {
    implicit val exe = EventSystem.workerPool.get

    val duration = Duration.create(1, TimeUnit.MINUTES)
    implicit val timeout:Timeout = Timeout.apply(duration)

    val fm = EventSystem.state ? Members
    Await.result(fm, duration) match {
      case Members(members: Array[Address], _) =>
        val f = for(m <- members) yield EventSystem.system.actorSelection(m.toString + "/user/"+ClusterState.name) ? AskOnNode(id, params)
        val lf = Future.sequence(f.toList)
        Await.result(lf, duration) match {
          case l =>
            val al = new java.util.ArrayList[Serializable](l.size)
            for(i <- l) al.add(i match {
              case s:Serializable => s
            })
            al
        }
    }
  }

}
