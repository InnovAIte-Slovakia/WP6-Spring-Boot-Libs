package com.gratex.bl.events.graph

import com.gratex.bl.events.EventSystem
import com.gratex.bl.interfaces.cron.{InterruptException, Stoppable}
import com.gratex.bl.scope.ExecutionScopeRunnable
import com.gratex.bl.util.CloneUtils

import java.util.concurrent.CompletableFuture
import java.util.concurrent.atomic.AtomicInteger
import java.util.function.BiConsumer
import scala.collection.mutable
import scala.jdk.CollectionConverters.*
import scala.util.control.NonFatal

class Stages {

  def sequential[T](arg:java.util.Map[String,IStage[T]]) = new SequentialStage(arg)
  def parallel[T](arg:java.util.Map[String,IStage[T]]) = new ParallelStage(arg)

  class SequentialStage[T](override val stages:java.util.Map[String, IStage[T]]) extends AbstractStage[T]{

    override def name(): String = "sequential"



    class SerialConsumer(as:Array[(String, IStage[T])], param:T) { //extends BiConsumer[Void, Throwable]{
      val res = new CompletableFuture[Void]
      val actual = new AtomicInteger(0)

      def accept(can:Boolean)(t: Void, u: Throwable): Unit = {
        try {
          if (u != null) {
            if(can) cancelParent(u)
            res.completeExceptionally(u)
          } else if (res.isCancelled) {
            var thr: Option[Throwable] = None
            if (res.isCompletedExceptionally) {
              try {
                res.get()
              } catch {
                case NonFatal(e) =>
                  thr = Some(e)
              }
            }
            cancel(thr.getOrElse(new InterruptException("cancel")))
          } else if (!res.isCompletedExceptionally) {
            val can = cancel
            if (can.isDefined) {
              res.completeExceptionally(can.get)
            } else {
              val ind = actual.incrementAndGet()
              if (ind == as.length) {
                res.complete(null)
              } else {
                new ExecutionScopeRunnable {
                  override protected def doRun(): Unit = {
                    val arg = CloneUtils.clone(param)
                    Graph.LOGGER.info("starting "+as(ind)._1)

                    val scf = as(ind)._2 match {
                      case as: AbstractStage[_] => as.start(arg, SequentialStage.this)
                      case a => a.start(arg)
                    }

                    Graph.LOGGER.info("completed "+as(ind)._1)
                    scf.whenComplete(accept(!as(ind)._2.isInstanceOf[AbstractStage[_]]))
                  }
                }.run()
              }
            }
          }
        }catch {
          case NonFatal(exc) =>
            Graph.LOGGER.error(exc.getMessage, exc)
        }
      }
    }

    override def start(t:T, par:AbstractStage[_]): CompletableFuture[Void] = {
      if(par != null) parent = Some(par)
      val can = cancel

      if(stages.isEmpty) {
        CompletableFuture.completedFuture(null)
      }else if(can.isDefined){
        val f = new CompletableFuture[Void]()
        f.completeExceptionally(can.get)
        f
      }else{
        val as: Array[(String, IStage[T])] = stages.asScala.toArray//.map(_._2)
        val res = new SerialConsumer(as, t)

        new ExecutionScopeRunnable {
          override protected def doRun(): Unit = {

            val arg = CloneUtils.clone(t)
            Graph.LOGGER.info("starting "+as.head._1)

            val scf = as.head._2 match {
              case as: AbstractStage[_] => as.start(arg, SequentialStage.this)
              case a => a.start(arg)
            }

            if(scf == null){
              throw new NullPointerException("start on "+as.head._1+" "+as.head._2+" is null")
            }

            Graph.LOGGER.info("completed "+as.head._1)
            scf.whenComplete(res.accept(!as.head._2.isInstanceOf[AbstractStage[_]]))
          }
        }.run()

        next.map(res.res.whenComplete(_)).getOrElse(res.res)

      }
    }
  }

  class ParallelStage[T](override val stages:java.util.Map[String, IStage[T]]) extends AbstractStage[T]{

    override def name(): String = "parallel"

    override def start(t:T, par:AbstractStage[_]): CompletableFuture[Void] = {
      if(par != null) parent = Some(par)
      val can = cancel

      //      @volatile
      //      var f: Option[CompletableFuture[Void]] = None

      if(stages.isEmpty) {
        CompletableFuture.completedFuture(null)
      }else if(can.isDefined){
        val f = new CompletableFuture[Void]()
        f.completeExceptionally(can.get)
        f
      }else {
        val l = stages.asScala.toArray.map{ s =>
          val cf = new CompletableFuture[Void]
          EventSystem.workerPool.get.submit(new ExecutionScopeRunnable{
            override protected def doRun(): Unit = {
              val arg = CloneUtils.clone(t)
              Graph.LOGGER.info("starting "+s._1)

              val scf = s._2 match {
                case as: AbstractStage[_] => as.start(arg, ParallelStage.this)
                case a => a.start(arg)
              }

              Graph.LOGGER.info("completed "+s._1)
              scf.whenComplete{ (v, exc) =>
                if(exc != null){
                  if(!s._2.isInstanceOf[AbstractStage[_]]) cancelParent(exc)
                  cf.completeExceptionally(exc)
                }else{
                  cf.complete(v)
                }
              }
            }
          })
          cf
        }

        val cfl = CompletableFuture.allOf(l: _*)
        cfl.whenComplete{ (_, exc) =>
          if(cfl.isCancelled) {
            cancel(if(exc == null) new InterruptException("cancel") else exc )
          }
        }

        next.map(cfl.whenComplete(_)).getOrElse(cfl)
      }
    }
  }

  abstract class AbstractStage[T] extends GraphStage[T]{
    @volatile
    var cancel:Option[Throwable] = None

    @volatile
    var parent: Option[AbstractStage[_]] = None

    @volatile
    var next: Option[BiConsumer[Void, _ >: Throwable]] = None

    override def whenComplete(action: BiConsumer[Void, _ >: Throwable]): Unit = {
      next = Some(action)
    }

    def cancelParent(t:Throwable):Unit = {
      val p = parent
      p match {
        case Some(p) => p.cancelParent(t)
        case None => cancel(t)
      }
    }

    def start(t:T, parent:AbstractStage[_]): CompletableFuture[Void]

    override def start(t: T): CompletableFuture[Void] = start(t, null)

    val stoped = mutable.ArrayBuffer[Stoppable]()

    def cancel(t:Throwable):Unit = {
      cancel = Some(t)

      val st = stages()
      if(st != null) for(s <- st.values().asScala) s match {
        case a:AbstractStage[_] => a.cancel(t)
        case st:Stoppable =>
          stoped.synchronized{
            if(!stoped.contains(st)){
              stoped += st
              new ExecutionScopeRunnable{
                override protected def doRun(): Unit = {
                  try {
                    st.stop()
                  } catch {
                    case NonFatal(e) =>
                      Graph.LOGGER.warn(e.getMessage, e)
                  }
                }
              }.run()
            }
          }
        case _ => // skip
      }
    }

  }

}
