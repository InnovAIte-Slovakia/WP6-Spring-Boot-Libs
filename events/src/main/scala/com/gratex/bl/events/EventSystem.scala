package com.gratex.bl.events

import com.gratex.bl.events.async.ReleaseCacheActor
import com.gratex.bl.events.cluster.ClusterState.{Debug, DebugInfo, Members}
import com.gratex.bl.events.handler.Event
import com.gratex.bl.events.handler.scheduler.EventScheduler.Complete
import com.gratex.bl.events.handler.scheduler.QueueMonitor.Check
import com.gratex.bl.events.log.StopActorPhase
import com.gratex.bl.interfaces.events.EventRef
import com.gratex.bl.observability.ObservabilityUtils
import org.apache.pekko.Done
import org.apache.pekko.actor.{ActorRef, ActorSelection, ActorSystem, Address, CoordinatedShutdown, Props}
import org.apache.pekko.cluster.{Cluster, Member}
import org.apache.pekko.management.cluster.bootstrap.ClusterBootstrap
import org.apache.pekko.management.scaladsl.PekkoManagement
import org.slf4j.event.Level

import java.io.{PrintWriter, StringWriter}
import java.lang.management.ManagementFactory
import java.security.SecureRandom
import java.time.*
import java.util
import java.util.concurrent.atomic.{AtomicBoolean, AtomicInteger, AtomicLong, AtomicReference}
import java.util.concurrent.*
import java.util.{Timer, TimerTask}
import scala.concurrent.{Await, ExecutionContextExecutorService, Future}
import scala.jdk.CollectionConverters.*
//import akka.management.cluster.bootstrap.ClusterBootstrap
//import akka.management.scaladsl.AkkaManagement
import com.gratex.bl.discovery.{DiscoveryService, NodeLookup}
import com.gratex.bl.events.cluster.ClusterState
import com.gratex.bl.events.handler.EventQueue
import com.gratex.bl.events.handler.scheduler.{EventScheduler, QueueMonitor}
import com.gratex.bl.events.jmx.EventJmx
import com.gratex.bl.events.quartz.Quartz
import com.gratex.bl.scope.ExecutionScopeRunnable
import org.apache.pekko.pattern.*
import org.apache.pekko.util.Timeout

import scala.concurrent.duration.*
//import com.gratex.opentracing.TracerX
import com.typesafe.config.{ConfigFactory, ConfigRenderOptions, ConfigValueFactory}
import org.slf4j.LoggerFactory

import javax.management.ObjectName
import scala.concurrent.ExecutionContext
import scala.io.Source
import scala.language.postfixOps
import scala.util.control.NonFatal
import scala.util.{Failure, Success}

object EventSystem extends AutoCloseable with ThreadFactory with Thread.UncaughtExceptionHandler{

  def getProp(nm:String) = {
    var p = System.getProperty(nm)
    if(p == null || p.isEmpty) p = System.getenv(nm)
    if(p != null && p.isEmpty) p = null
    p
  }

  val akkaRole:AkkaRole = {
    val init = getProp("application.akka.initialize")
    if("false" == init) AkkaRole.client else AkkaRole.server
  }

  /** sec */
  val delayWindow = 30

  /** sec */
  val realTimeWindow = 30

  val log = LoggerFactory.getLogger(classOf[AkkaEventService])

  val poolNumber = new AtomicInteger(1)
  val group = Thread.currentThread().getThreadGroup

  override def newThread(r: Runnable) = {
    val nm = "EventSystem-thread-" + poolNumber.getAndIncrement()
    val t = new Thread(group, r, nm)
    t.setUncaughtExceptionHandler(this)
    if (t.isDaemon) t.setDaemon(false)
    if (t.getPriority != Thread.NORM_PRIORITY) t.setPriority(Thread.NORM_PRIORITY)
    t
  }

  override def uncaughtException(t: Thread, e: Throwable):Unit={
    log.error("uncaughtException:"+t+"=>"+e.getMessage, e)
  }

  /* val systemWorkerPool = {
    val t = new ThreadPoolExecutor(3, 3, 60L, TimeUnit.SECONDS, new ArrayBlockingQueue[Runnable](1024, true), this)
    t.allowCoreThreadTimeOut(true)
    ExecutionContext.fromExecutorService(t)
  } */

  @volatile
  var workerPool : Option[ExecutionContextExecutorService] = None 
    
  def initWorkerPool(size:String): Unit = {
    val poolSize = if(size != null && size.matches("[0-9]+")) size.toInt else Math.max(2 * EventQueue.cpu2x, 32)
    val t = new ThreadPoolExecutor(poolSize, poolSize, 60L, TimeUnit.SECONDS, new ArrayBlockingQueue[Runnable](1024, true), this)
    t.allowCoreThreadTimeOut(true)
    workerPool = Some ( ExecutionContext.fromExecutorService(t) )
  }

  /* val eventWorkerPool = {
    val size = getProp("application.akka.event.pool.size")
    val poolSize = if(size != null && size.matches("[0-9]+")) size.toInt else Math.max(EventQueue.cpu2x, 16)
    val t = new ThreadPoolExecutor(poolSize, poolSize, 60L, TimeUnit.SECONDS, new ArrayBlockingQueue[Runnable](1024, true), this)
    t.allowCoreThreadTimeOut(true)
    ExecutionContext.fromExecutorService(t)
  } */

  @volatile var system : ActorSystem = _
  @volatile var managementSystem :PekkoManagement = _

//  val coordinator = system.actorOf(Props[EventCoordinator], EventCoordinator.name)
  @volatile var queueMonitor : ActorRef = _ // system.actorOf(Props[QueueMonitor], QueueMonitor.name)

  @volatile var scheduler : ActorRef = _ // system.actorOf(Props[EventScheduler], EventScheduler.name)

  // create state as last actor
  @volatile var state : ActorRef = _ // system.actorOf(Props[ClusterState], ClusterState.name)

  @volatile var release : ActorRef = _ // system.actorOf(Props[ClusterState], ClusterState.name)

  val initialized = new AtomicBoolean(false)
  val initializedUp = new AtomicBoolean(false)
//  val initializedDone = new AtomicBoolean(false)

  def nodes(): java.util.Set[String] ={
    import scala.jdk.CollectionConverters.*
    Cluster(system).state.members.map(_.toString()).asJava
  }

  def clusterState(): Serializable = {
    implicit val timeout : Timeout = Timeout(5.seconds)

    import scala.jdk.CollectionConverters.*
    val cl = Cluster(system)

    val di = Await.result(EventSystem.state ? Debug, 5.seconds) match {
      case i : DebugInfo => i
    }

//    val si = Await.result(EventSystem.scheduler ? DebugEvent, 5.seconds) match {
//      case i: DebugEventInfo => i
//    }

    "<html><body>selfRoles: " + cl.selfRoles.mkString(" ") + "<br>" +
      "selfAddress: " + cl.selfAddress + "<br>" +
      "selfMember: " + cl.selfMember + "<br>" +
      "selfDataCenter: " + cl.selfDataCenter + "<br>" +
      "leader: " + cl.state.leader + "<br>" +
      "roleLeaderMap: " + cl.state.roleLeaderMap.mkString("|") + "<br>" +
      "unreachable: " + cl.state.unreachable.mkString("|") + "<br>" +
      "seenBy: " + cl.state.seenBy.mkString(" ") + "<br>" +
      "unreachableDataCenters: " + cl.state.unreachableDataCenters.mkString(" ") + "<br>" +
      "members: " + cl.state.members.map(_.toString()).mkString(" ") + "<br>" +
      "<br>" +
      "lastTick: "+  Instant.ofEpochMilli( Quartz.lastTick() ) + "<br>" +
      "lastTickSet: "+  Quartz.lastTickSet() + "<br>" +
      "state: "+  di.state + "<br>" +
      "stateMembers: "+  di.members.mkString(" ") + "<br>" +
      "master: "+ di.master +
     // "<br>" +
      // "processing: " + si.procs + "<br>" +
    "</body></html>"
  }

  def init(ds: NodeLookup, config:String, appName:String, single:Boolean, size:String):Unit={
    initWorkerPool(size)
    
    new Thread(new ExecutionScopeRunnable(){
      override protected def doRun(): Unit = {
        try {
          doInit(ds, config, appName, single)
        }catch{
          case e :Exception =>
            closing = true
            throw e
        }finally {
          starting = false
          if (closing) {
            close()
          }
        }

      }
    }).start()
  }

  def doInit(ds: NodeLookup, config:String, appName:String, single:Boolean):Unit={
//    val init = getProp("application.akka.initialize")
    if(initialized.compareAndSet(false, true)) {
      var configFile = "akka"
      var management = false
      //val kn = getProp("application.akka.kubernetes.name")
      if(config != null &&  config.nonEmpty){
        configFile = config
        management = true
      }

      log.info("Loading akka config with name: " + configFile)
      var conf = if(management) {
        val cf = getClass.getResourceAsStream("/"+configFile+".conf")|{ is =>
          if(is == null) throw new RuntimeException("/"+configFile+".conf not found")
          Source.fromInputStream(is, "UTF-8").getLines().mkString("\n")
        }
        val c = ConfigFactory.parseString(cf)
        ConfigFactory.load(c)
      }else{
        ConfigFactory.load()
      }

      conf = conf.withValue("pekko.actor.allow-java-serialization", ConfigValueFactory.fromAnyRef("on"))

      if(log.isDebugEnabled) {
        log.debug(conf.root().render(ConfigRenderOptions.concise))
      }

      system = ActorSystem(appName, conf)

      if (management) {
        managementSystem = PekkoManagement(system)
        managementSystem.start()
        ClusterBootstrap(system).start()
      }

      val cluster = Cluster(system)

      cluster.registerOnMemberUp({
        if(initializedUp.compareAndSet(false, true)) {

          queueMonitor = system.actorOf(Props[QueueMonitor](), QueueMonitor.name)
          scheduler = system.actorOf(Props[EventScheduler](), EventScheduler.name)
          state = system.actorOf(Props[ClusterState](), ClusterState.name)
          release = system.actorOf(Props[ReleaseCacheActor](), ReleaseCacheActor.name)
//          val metricListener = system.actorOf(Props[MetricsListener](), MetricsListener.name)

          implicit val timeout: Timeout = 5 seconds
          implicit val ec: scala.concurrent.ExecutionContext = scala.concurrent.ExecutionContext.global

          val actorList = List(state, queueMonitor, scheduler, release)
          val coordinatedShutdown = CoordinatedShutdown(system)
          /*
          coordinatedShutdown.addTask(CoordinatedShutdown.PhaseBeforeServiceUnbind, "Shutdown actor test before unbind") {
            // () => Future.sequence(actorList.map(actor => actor.ask(StopActorPhase(CoordinatedShutdown.PhaseBeforeServiceUnbind)))).map(_ => Done)
            () =>
              actorList.foreach(actor => Await.result(akka.pattern.gracefulStop(actor, 5 seconds), 5 seconds))
              return Done
          }
          */
          /*
          coordinatedShutdown.addTask(CoordinatedShutdown.PhaseBeforeActorSystemTerminate, "Shutdown actor test before actor system") {
            () => Future.sequence(actorList.map(actor => actor.ask(StopActorPhase(CoordinatedShutdown.PhaseBeforeActorSystemTerminate)))).map(_ => Done)
          }
          */




          //lazy val span = Metrics.span("sleep")
          if (akkaRole == AkkaRole.server) {
            var cnt = 0
            while (cnt < 25 && cluster.state.members.isEmpty) {
              cnt += 1;
              new ExecutionScopeRunnable(() => {
                //     span.addEvent("100")
                Thread.sleep(100)
              }).run()
            }

            if (cnt < 25) {
              new ExecutionScopeRunnable(() => {
                //   span.addEvent("250")
                Thread.sleep(250)
              }).run()
              tick()
            }

            val delay = delayWindow.seconds
            system.scheduler.scheduleAtFixedRate(delay, delay, state, ClusterState.Tick)(system.dispatcher)


            if (single) {
              Thread.sleep(250)
              tick()
              Thread.sleep(250)
              tick()
            }

          }

        }
      })

      val pbs = ManagementFactory.getPlatformMBeanServer
      for (b <- Seq(new EventJmx)) {
        val c = b.getClass
        pbs.registerMBean(b, new ObjectName(c.getPackage.getName + ":type=monitor/" + c.getSimpleName))
      }


    }

  }

  def complete(component: String, e: EventRef): Unit = {
    try {
      implicit val timeout : Timeout = Timeout(5.seconds)
      val eventScheduler = queueMonitor.ask(Check(Event(component, e, LocalDateTime.now(), true)))
      val eventSchedulerRes = Await.result(eventScheduler, 1.minutes)
      eventSchedulerRes match {
        case o: Option[ActorSelection] =>
          o match {
            case Some(s) =>
              for(id <- e.getEntityIds.asScala){
                s ! Complete(Event(component, new EventRef(false, e.getBeanName, java.util.Set.of(id)), LocalDateTime.now(), true))
              }
            case None =>
          }
      }
    } catch {
      case NonFatal(e) =>
        log.error(e.getMessage, e)
    }
  }


  def isRunning(component:String, e:EventRef):Boolean = {
    implicit val timeout : Timeout = Timeout(5.seconds)
    try {
      val eventScheduler = queueMonitor.ask( Check(Event(component, e, LocalDateTime.now(), true)) )
      val eventSchedulerRes = Await.result(eventScheduler, 1.minutes)
      eventSchedulerRes match {
        case o:Option[ActorSelection] =>
          o match{
            case Some(s) =>
              val mch = s.ask( Check(Event(component, e, LocalDateTime.now(), true)) )
              val res = Await.result(mch, 1.minutes)
              res match {
                case b:Boolean => b
              }
            case None =>
              true
          }
      }
    }catch {
      case NonFatal(e) =>
        log.error(e.getMessage, e)
        true
    }
  }

  def tick():Unit={
    EventSystem.state ! ClusterState.Tick
  }

  @volatile var starting = true
  @volatile var closing = false

  override def close():Unit={
    closing = true

    if(starting){
      return
    }

    implicit val timeout: Timeout = Timeout(10.minutes)

    // val pools = List(workerPool) // eventWorkerPool,systemWorkerPool

    if (managementSystem != null){
      val cdm = new CountDownLatch(1)
      managementSystem.stop().onComplete{ _ =>
        cdm.countDown()
      }(workerPool.get)
      cdm.await(1, TimeUnit.MINUTES)
    }

    if(state != null) {
      val cd = new CountDownLatch(1)

      (state ? ClusterState.Leave).onComplete { _ =>
        cd.countDown()
      }(workerPool.get)

      cd.await(30, TimeUnit.SECONDS)
    }

    if(system != null){
      val cd = new CountDownLatch(1)

      system.terminate().onComplete { _ =>
        cd.countDown()
      }(workerPool.get)

      cd.await(30, TimeUnit.SECONDS)
    }

    workerPool.get.shutdown()
    workerPool.get.awaitTermination(1, TimeUnit.MINUTES)
  }

  case object Trace
  case class Trace(trace:String)

  def trace(actor:ActorRef):String = {
    import org.apache.pekko.pattern.ask

    import scala.concurrent.duration.*

    implicit val timeout : Timeout = Timeout(1.minute)

    val cd = new CountDownLatch(1)
    val ar = new AtomicReference[String]()

    (actor ? Trace).onComplete { m =>
      m match {
        case Success(v) =>
          v match {
            case Trace(m) =>
              ar.set(m)
          }
        case Failure(e) =>
          val sw = new StringWriter()
          new PrintWriter(sw)|{ pw =>
            e.printStackTrace(pw)
          }
          ar.set(sw.toString)
      }
      cd.countDown()
    }(EventSystem.workerPool.get)

    cd.await(1, TimeUnit.MINUTES)
    ar.get()
  }

}
