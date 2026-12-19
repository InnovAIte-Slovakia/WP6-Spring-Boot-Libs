package com.gratex.bl.events.async

import com.gratex.bl.events.EventSystem
import com.gratex.bl.events.async.ReleaseCacheActor.*
import com.gratex.bl.events.cluster.ClusterState
import com.gratex.bl.events.cluster.ClusterState.Members
import com.gratex.bl.events.log.{LoggedActor, StopActorPhase}
import com.gratex.bl.interfaces.cache.release
import com.gratex.bl.interfaces.cache.release.{ReleaseCache, ReleaseCacheService}
import com.gratex.bl.scope.ExecutionScopeRunnable
import org.apache.pekko.actor.Actor

import java.util
import scala.jdk.CollectionConverters.*


object ReleaseCacheActor extends ReleaseCacheService {

  val name = "release"

  case class Release(tpe: String)
  case class ReleaseCode(tpe: String, code:Object)
  case class ReleaseAll(time: Long)

  case class DoRelease(tpe: String)
  case class DoReleaseCode(tpe: String, code:Object)
  case class DoReleaseAll(time: Long)

  val l = new util.ArrayList[ReleaseCache](1)

  override def register(c: ReleaseCache): Unit = {
    l.synchronized {
      l.add(c)
    }
  }

  def doRelease(tpe: String): Unit = {
    EventSystem.workerPool.get.execute(new ExecutionScopeRunnable(){
      override protected def doRun(): Unit = {
        l.synchronized {
          for (i <- l.asScala) {
            i.release(tpe)
          }
        }
      }
    })
  }

  def doRelease(tpe: String, code:Object): Unit = {
    EventSystem.workerPool.get.execute(new ExecutionScopeRunnable(){
      override protected def doRun(): Unit = {
        l.synchronized {
          for (i <- l.asScala) {
            i.release(tpe, code)
          }
        }
      }
    })
  }

  def doReleaseAll(time: Long): Unit = {
    EventSystem.workerPool.get.execute(new ExecutionScopeRunnable(){
      override protected def doRun(): Unit = {
        l.synchronized {
          for (i <- l.asScala) {
            i.releaseAll(time)
          }
        }
      }
    })
  }

  override def release(tpe: String, code: Object): Unit = {
    EventSystem.release ! ReleaseCode(tpe, code)
  }

  override def release(tpe: String): Unit = {
    EventSystem.release ! Release(tpe)
  }

  override def releaseAll(time: Long): Unit = {
    EventSystem.release ! ReleaseAll(time)
  }

}

class ReleaseCacheActor extends LoggedActor{

  private var stackRelease: List[String] = Nil
  private var stackReleaseCode: List[(String, Object)] = Nil
  private var stackReleaseAll: List[Long] = Nil

  override def receive = traceReceive {

    case Release(tpe) =>
      stackRelease = tpe :: stackRelease
      EventSystem.state ! Members

    case ReleaseCode(tpe, code) =>
      stackReleaseCode = (tpe, code) :: stackReleaseCode
      EventSystem.state ! Members

    case ReleaseAll(time) =>
      stackReleaseAll = time :: stackReleaseAll
      EventSystem.state ! Members

    case Members(mm, self) =>
      for(m <- mm if m != self) {
        val ar = context.system.actorSelection(m.toString + "/user/" + ReleaseCacheActor.name)
        for(i <- stackRelease) ar ! DoRelease(i)
        for(i <- stackReleaseCode) ar ! DoReleaseCode(i._1, i._2)
        for(i <- stackReleaseAll) ar ! DoReleaseAll(i)
      }

      stackRelease = Nil
      stackReleaseCode = Nil
      stackReleaseAll = Nil

    case DoRelease(tpe) =>
      ReleaseCacheActor.doRelease(tpe)

    case DoReleaseCode(tpe, code) =>
      ReleaseCacheActor.doRelease(tpe, code)

    case DoReleaseAll(time) =>
      ReleaseCacheActor.doReleaseAll(time)

    case StopActorPhase(sap) =>
      log.info(sap)
      sender() ! None
  }

}

