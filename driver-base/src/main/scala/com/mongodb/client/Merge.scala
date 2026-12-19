

package com.mongodb.client

import com.gratex.bl.boot.utils.filter.BsonFilter
import com.gratex.bl.database.PathInfo
import com.gratex.rqlAntlr.xpath.XNode

import java.util
import scala.collection.mutable
import scala.jdk.CollectionConverters.*

class Merge(ti:PathInfo, convert: java.util.function.Function[AnyRef, AnyRef]) {

  def clone[T](o:T):T = {
    o match {
      case m: util.Map[_, _] =>
        val hm = new util.HashMap[String, Object](m.size())
        for(e <- m.asInstanceOf[util.Map[String, Object]].asScala) hm.put(e._1, clone(e._2))
        hm.asInstanceOf[T]
      case l: util.Collection[_] =>
        val hm = new util.ArrayList[Object](l.size())
        for(e <- l.asInstanceOf[util.Collection[Object]].asScala) hm.add(clone(e))
        hm.asInstanceOf[T]
      case a => a
    }
  }

  def apply(obj: util.Map[String, Object], update:Object, arrayFilters:util.List[_], insert:Boolean): util.Map[String, Object] = {
    var res = clone(obj)
    update match{
      case m: util.Map[_, _] =>
        if(m.size() == 1 && m.containsKey("$combine")){
          m.get("$combine") match {
            case l: util.Collection[_] =>
              for(i <- l.asScala){
                i match {
                  case m: util.Map[_, _] =>
                    res = process(res, m.asInstanceOf[util.Map[String, Object]], arrayFilters, insert)
                }
              }
          }
        }else {
          res = process(res, m.asInstanceOf[util.Map[String, Object]], arrayFilters, insert)
        }
      case l: util.Collection[_] =>
        for(i <- l.asScala){
          i match {
            case m: util.Map[_, _] =>
              res = process(res, m.asInstanceOf[util.Map[String, Object]], arrayFilters, insert)
          }
        }
      case null => // ignore
    }
    res
  }

  def process(obj: util.Map[String, Object], update:util.Map[String, Object], arrayFilters:util.List[_], insert:Boolean): util.Map[String, Object] = {
    val filters = mutable.Map[String, XNode]()
    if(arrayFilters != null){
      for(i <- arrayFilters.asScala){
        i match {
          case m : util.Map[_, _] =>
            val om = m.asInstanceOf[util.Map[String, Object]]

            val key = om.keySet().asScala.head
            val ind = key.indexOf(".")
            val pref = key.substring(0, ind)

            val nm = new util.HashMap[String,Object]()
            for(j <- om.asScala){
              nm.put(j._1.substring(ind+1), j._2)
            }

            val n = BsonFilter.apply(nm)
            filters.put(pref, n)
        }
      }
    }

    for(e <- update.asScala){
      e._1 match {
        case "$setOnInsert" =>
          if(insert) {
            e._2 match {
              case pv: util.Map[_, _] =>
                obj.putAll(pv.asInstanceOf[util.Map[String, Object]])
            }
          }
        case "$inc" =>
          e._2 match {
            case pv : util.Map[_, _] =>
              for(pve <- pv.asInstanceOf[util.Map[String, Object] ].asScala){
                inc(pve._1.split("\\.").toList, obj, pve._2, filters.toMap)
              }
          }
        case "$set" =>
          e._2 match {
            case pv : util.Map[_, _] =>
              for(pve <- pv.asInstanceOf[util.Map[String, Object] ].asScala){
                set(pve._1.split("\\.").toList, obj, pve._2, filters.toMap)
              }
          }
        case "$push" =>
          e._2 match {
            case pv : util.Map[_, _] =>
              for(pve <- pv.asInstanceOf[util.Map[String, Object] ].asScala){
                if(pve._2.isInstanceOf[util.Map[_,_]]
                  && pve._2.asInstanceOf[util.Map[String,_]].size() == 1
                  && pve._2.asInstanceOf[util.Map[String,_]].asScala.head._1 == "$each"
                ){
                  val l =  pve._2.asInstanceOf[util.Map[String,Object]].asScala.head._2 match {
                    case x : util.List[_] =>
                      x.asInstanceOf[util.List[Object]]
                  }
                  val pth = pve._1.split("\\.").toList
                  for(y <- l.asScala){
                    push(pth, obj, y, filters.toMap)
                  }
                }else {
                  push(pve._1.split("\\.").toList, obj, pve._2, filters.toMap)
                }
              }
          }
        case "$addToSet" =>
          e._2 match {
            case pv : util.Map[_, _] =>
              for(pve <- pv.asInstanceOf[util.Map[String, Object] ].asScala){
                addToSet(pve._1.split("\\.").toList, obj, pve._2, filters.toMap)
              }
          }
        case "$pull" =>
          e._2 match {
            case pv : util.Map[_, _] =>
              for(pve <- pv.asInstanceOf[util.Map[String, Object] ].asScala){
                pull(pve._1.split("\\.").toList, obj, pve._2, filters.toMap)
              }
            case f:String =>
              pull(f.split("\\.").toList, obj, null, filters.toMap)
          }
        case "$unset" =>
          e._2 match {
            case pv : util.Map[_, _] =>
              for(pve <- pv.asInstanceOf[util.Map[String, Object]].asScala){
                unset(pve._1.split("\\.").toList, obj, filters.toMap)
              }
            case f:String =>
              unset(f.split("\\.").toList, obj, filters.toMap)
          }
        case a =>
          throw new RuntimeException("not implemented "+a+" "+e._2)
      }
    }
    obj
  }

  def create(f:String): Object = {
    if(f.matches("[0-9]+")) {
      new util.ArrayList[Object](1)
    }else {
      new util.HashMap[String, Object](1)
    }
  }

  def unset(path:List[String], obj:Object, filters:Map[String, XNode]):Unit = {
    val f = path.head
    obj match {
      case mm:util.Map[_, _] =>
        val m = mm.asInstanceOf[util.Map[String, Object]]
        if(path.tail.isEmpty){
          m.remove(f)
        }else{
          val x = m.get(f)
          if(x != null){
            unset(path.tail, x, filters)
          }
        }
      case ll:util.List[_] =>
        val l = ll.asInstanceOf[util.List[Object]]
        if(path.tail.isEmpty){
          if(f.matches("[0-9]+")) {
            val i = f.toInt
            if (i < l.size()) {
              l.remove(i)
            }
          }
        }else{
          if(f.matches("[0-9]+")) {
            val i = f.toInt
            if (i < l.size()) {
              val x = l.get(i)
              if(x != null){
                unset(path.tail, x, filters)
              }
            }
          }else if(f.startsWith("$[") && f.endsWith("]")){
            val filter = filters.get(f.substring(2, f.length - 1))
            if(filter.isDefined){
              val cnd = filter.get
              var inds:List[Int] = Nil
              for(i <- l.asScala.zipWithIndex){
                if(cnd.apply(i._1) != null){
                  inds = i._2 :: inds
                }
              }

              for(i <- inds){
                unset(path.tail, l.get(i), filters)
              }
            }
          }
        }
    }
  }

  def push(path:List[String], obj:Object, v:Object, filters:Map[String, XNode]):Unit = {
    setToPath(path, obj, filters){ i =>
      if(i == null){
        val al = new util.ArrayList[Object](1)
        al.add(v)
        al
      }else{
        i match {
          case al: java.util.Collection[_] =>
            val x = al.asInstanceOf[java.util.Collection[Object]]
            x.add(v)
            x
        }
      }
    }
  }

  def addToSet(path:List[String], obj:Object, v:Object, filters:Map[String, XNode]):Unit = {
    setToPath(path, obj, filters) {
      case alx: java.util.Collection[_] =>
        val al = alx.asInstanceOf[java.util.Collection[Object]]
        var found = false
        for(z <- al.asScala if v.equals(z) ){
          found = true
        }
        if(!found){
          al.add(v)
        }
        al
      case null =>
        val s = new util.ArrayList[Object]()
        s.add(v)
        s
    }
  }

  def pull(path:List[String], obj:Object, v:Object, filters:Map[String, XNode]):Unit = {
    setToPath(path, obj, filters) {
      case al: java.util.Collection[_] =>
        val x = al.asInstanceOf[java.util.Collection[Object]]
        if (!x.isEmpty) {
          if(v == null){
            new util.ArrayList[Object](0)
          }else {
            val cnd = new ToJson(ti, convert).traverseSql(v, path)
            cnd match {
              case cndMap:java.util.Map[_, _] =>
                val xCnd = BsonFilter.apply(cnd.asInstanceOf[java.util.Map[String, Object]])

                val nc = new util.ArrayList[Object](x.size())
                for (e <- x.asScala if xCnd.apply(e) == null) nc.add(e)

                nc
              case cndVal =>
                val nc = new util.ArrayList[Object](x.size())
                for (e <- x.asScala if e != cndVal) nc.add(e)

                nc
            }

          }
        } else x
      case null => null
    }
  }

  def inc(path:List[String], obj:Object, v:Object, filters:Map[String, XNode]):Unit = {
    setToPath(path, obj, filters){ i =>
      if(i == null) v
      else{
        val n = BigDecimal(i.toString) + BigDecimal(v.toString)
        n.underlying()
      }
    }
  }

  def setToPath(path:List[String], obj:Object, filters:Map[String, XNode])(fn: Object => Object):Unit = {
    val f = path.head
    obj match {
      case mm:util.Map[_, _] =>
        val m = mm.asInstanceOf[util.Map[String, Object]]
        if(path.tail.isEmpty){
          m.put(f, fn(m.get(f)))
        }else{
          val oo = m.get(f)
          if(oo == null){
            val c = create(path.tail.head)
            m.put(f, c)
            setToPath(path.tail, c, filters)(fn)
          }else{
            setToPath(path.tail, oo, filters)(fn)
          }

        }
      case ll:util.List[_] =>
        val l = ll.asInstanceOf[util.List[Object]]
        if(path.tail.isEmpty){
          if(f.matches("[0-9]+")){
            val i = f.toInt
            if(i < l.size()){
              l.set(i, fn(l.get(i)))
            }else{
              l.add(fn(null))
            }
          }else if(f.startsWith("$[") && f.endsWith("]")){
            val filter = filters.get(f.substring(2, f.length - 1))
            if(filter.isDefined){
              val cnd = filter.get
              var inds:List[Int] = Nil
              for(i <- l.asScala.zipWithIndex){
                if(cnd.apply(i._1) != null){
                  inds = i._2 :: inds
                }
              }

              for(i <- inds){
                l.set(i, fn(l.get(i)))
              }
            }else {
              l.add(fn(null))
            }
          }
        }else{
          val oo = if(f.matches("[0-9]+")){
            val i = f.toInt
            if(i < l.size()){
              Some(l.get(i))
            }else{
              None
            }
          }else{

            if(f.startsWith("$[") && f.endsWith("]")){
              val filter = filters.get(f.substring(2, f.length - 1))
              if(filter.isDefined){
                val cnd = filter.get
                var inds:Option[Int] = None
                for(i <- l.asScala.zipWithIndex){
                  if(cnd.apply(i._1) != null){
                    inds = Some(i._2)
                  }
                }

                inds.map(i => l.get(i))
              }else {
                None
              }
            }else None
          }

          if(oo.isDefined){
            setToPath(path.tail, oo.get, filters)(fn)
          }else{
            val c = create(path.tail.head)
            l.add(c)
            setToPath(path.tail, c, filters)(fn)
          }
        }
    }
  }

  def set(path:List[String], obj:Object, v:Object, filters:Map[String, XNode]):Unit = {
    setToPath(path, obj, filters){ _ => v }
  }

}

