package com.gratex.bl.sql

import com.gratex.AutoClose
import com.mongodb.client.{Database, SqlConnection}

import java.security.MessageDigest
import java.util
import scala.collection.mutable.ArrayBuffer

class TableDataDiff(nm:String, pk:String, ds: SqlConnection) {
  if(!Database.exists(ds, "tableDataDiff")){
    ds.session{ c =>
      c.prepareStatement("CREATE TABLE tableDataDiff( tNm nchar(1000) NULL, rId nchar(1000) NULL, hash nchar(1000) NULL )")|{ ps =>
        ps.executeUpdate()
      }
    }
  }

  val str = Database.tableStructure(nm, ds)

  case class RowHash(id:String, hash: String)

  val old = ds.session { c =>
    c.prepareStatement("select rId, hash from tableDataDiff where tNm = ?")|{ ps =>
      ps.setString(1, nm)
      ps.executeQuery()|{ rs =>
        val al = ArrayBuffer[RowHash]()
        while (rs.next() ){
          al += RowHash(rs.getString(1), rs.getString(2))
        }
        al.map(e => (e.id, e.hash)).toMap
      }
    }
  }

  val act = ds.session { c =>
    val cols = str.keys.toList.sorted
    c.prepareStatement("select "+cols.mkString(", ")+" from "+nm)|{ ps =>
      ps.executeQuery()|{ rs =>
        val al = ArrayBuffer[RowHash]()
        while (rs.next() ){

          val digest = MessageDigest.getInstance("SHA-256")
          var idValue:String = ""

          for(c <- cols){
            val v = String.valueOf(rs.getObject(c))
            if(c.equalsIgnoreCase(pk) ){
              idValue = v
            }else{
              digest.update(v.getBytes("UTF-8"))
            }
          }

          al += RowHash(idValue, bytesToHex(digest.digest()))
        }
        al.map(e => (e.id, e.hash)).toMap
      }
    }
  }

  def diff() = new TableDiffResult {
    override def inserted(): util.Set[String] = {
      val s = new util.HashSet[String]()
      for(a <- act.keys if ! old.contains(a)) s.add(a)
      s
    }

    override def updated(): util.Set[String] = {
      val s = new util.HashSet[String]()
      for(a <- act.keys if old.contains(a) && old(a) != act(a)) s.add(a)
      s
    }

    override def deleted(): util.Set[String] = {
      val s = new util.HashSet[String]()
      for(a <- old.keys if ! act.contains(a)) s.add(a)
      s
    }
  }

  def update():Unit = {
    ds.session { c =>
      c.prepareStatement("delete from tableDataDiff where tNm = ?") | { ps =>
        ps.setString(1, nm)
        ps.executeUpdate()
      }
      if(act.nonEmpty){
        c.prepareStatement("insert into tableDataDiff(tNm, rId, hash) values (?, ?, ?)")| { ps =>
          for (a <- act.keys) {
            ps.setString(1, nm)
            ps.setString(2, a)
            ps.setString(3, act(a))
            ps.addBatch()
          }
          ps.executeBatch()
        }

      }
    }
  }

  private def bytesToHex(hash: Array[Byte]) = {
    val hexString = new StringBuilder(2 * hash.length)
    for (i <- hash.indices) {
      val hex = Integer.toHexString(0xff & hash(i))
      if (hex.length == 1) hexString.append('0')
      hexString.append(hex)
    }
    hexString.toString
  }

}
