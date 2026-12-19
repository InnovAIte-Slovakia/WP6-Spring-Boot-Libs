package com.gratex.bl.events.graph

import com.gratex.bl.interfaces.cron.Stoppable
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should

import java.util.concurrent.CompletableFuture
import scala.jdk.CollectionConverters.*

class StagesGraphTest extends AnyFunSuite with should.Matchers {

  trait StopStage extends IStage[Object] with Stoppable

  def stage(nm:String, delay:Long, exc:Boolean):IStage[Object] = new StopStage(){

    override def stop(): Unit = {
      println("stop "+nm)
    }

    override def start(t: Object): CompletableFuture[Void] = {
      val f = new CompletableFuture[Void]
      println("start "+nm)
      Thread.sleep(1000 * delay)
      if(exc) f.completeExceptionally(new RuntimeException(nm))
      else f.complete(null)
      println("end "+nm)
      f
    }
  }

  def seq(s: IStage[Object]*): GraphStage[Object] = Graph.sequential(s.asJava)
  def par(s:IStage[Object]*): GraphStage[Object] = Graph.parallel(s.asJava)

  test("graph"){
    (new Graph).afterPropertiesSet()

    val p = seq(
      par(
        stage("1", 1, false),
        stage("2", 1, false)
      ),
      par(
        seq(
          stage("x", 1, false),
        ),
        seq(
          stage("y", 2, false),
          stage("z", 1, false),
        )
      ),
      par(
        stage("3", 1, false),
        stage("4", 1, false)
      )
    )

    p.start().get()
  }

}
