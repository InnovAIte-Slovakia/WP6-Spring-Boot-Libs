//package com.gratex.bl.cluster
//
//import java.util
//
//import com.gratex.bl.discovery.DiscoveryService
//import com.gratex.bl.events.AkkaEventService
//import com.gratex.bl.hazelcast.{HazelcastClusterElection, HazelcastNodeLookup}
//import com.gratex.bl.interfaces.events.EventComponent
//import com.hazelcast.config.Config
//import com.hazelcast.core.{Hazelcast, HazelcastInstance}
//
//class ClusterTest extends AnyFunSuite with should.Matchers {
//
//  def hazelcast(port:Int, join:Set[Int]) = {
//    val cfg = new Config
//    cfg.getNetworkConfig.setPort(port)
//    for(p <- join) cfg.getNetworkConfig.getJoin.getTcpIpConfig.addMember("127.0.0.1:"+p)
//    Hazelcast.newHazelcastInstance(cfg)
//  }
//
//  def akka(hz:HazelcastInstance, port:Int, join:Set[Int]) = {
//    val ds = new DiscoveryService{
//      override def hostName(): String = "127.0.0.1:"+port
//      override def bindHostname(): String = hostName()
//      override def nodes(): util.List[String] = {
//        val l = new util.ArrayList[String]()
//        for(p <- join){
//          l.add("127.0.0.1:"+p)
//        }
//        l
//      }
//    }
//
//    val ce = new HazelcastClusterElection
//    ce.hazelcastInstance = hz
//    ce.afterPropertiesSet()
//
//    val ne = new HazelcastNodeLookup
//    ne.ds = ds
//    ne.hazelcastInstance = hz
//    ne.afterPropertiesSet()
//
//    val service = new AkkaEventService()
//    service.ds = ds
//    service.clusterElection = ce
//    service.nodeLookup = ne
//    service.akkaTcpPort = ""+port
//
//    service.components = new util.ArrayList[EventComponent]()
//
//
//    service.afterPropertiesSet()
//
//    service
//  }
//
//  test("node1"){
//    val hz = hazelcast(7891, Set(7892, 7893))
//    val ak = akka(hz, 7881, Set(7881, 7882, 7883))
//
//    System.in.read()
//
//  }
//
//  test("node2"){
//    val hz = hazelcast(7892, Set(7891, 7893))
//    val ak = akka(hz, 7882, Set(7881, 7882, 7883))
//
//    System.in.read()
//
//  }
//
//  test("node3"){
//    val hz = hazelcast(7893, Set(7891, 7892))
//    val ak = akka(hz, 7883, Set(7881, 7882, 7883))
//
//    System.in.read()
//
//  }
//
//  test("node4"){
//    val hz = hazelcast(7894, Set(7891, 7892, 7893))
//    val ak = akka(hz, 7884, Set(7881, 7882, 7883, 7884))
//
//    System.in.read()
//
//  }
//
//}
