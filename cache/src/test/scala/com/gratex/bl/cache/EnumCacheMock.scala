package com.gratex.bl.cache

import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.cache.AutoEnumCacheProvider
//import io.micrometer.core.instrument.simple.SimpleMeterRegistry
import org.mockito.Mockito.{mock, when}
import org.springframework.context.ApplicationContext

import java.time.LocalDateTime

object EnumCacheMock {

  def apply[T](providers:AutoEnumCacheProvider[_]*)(f: EnumCache => T):Unit={
    apply(1000, providers:_*)(f)
  }

  def apply[T](itmCnt:Int, providers:AutoEnumCacheProvider[_]*)(f: EnumCache => T) : Unit = {
    import scala.jdk.CollectionConverters.*

    val ec = new EnumCache

    try {
      ec.itmCnt = itmCnt

      ec.providerList = providers.asJava
      //ec.mr = new SimpleMeterRegistry

      val tx = mock(classOf[TransactionContext])
      when(tx.getTransactionTime).thenReturn(LocalDateTime.now())

      val appCtx = mock(classOf[ApplicationContext])
      when(appCtx.getBean(classOf[TransactionContext])).thenReturn(tx)

      ec.setApplicationContext(appCtx)
      ec.afterPropertiesSet()

      f(ec)
    }finally {
      ec.destroy()
    }
  }

}
