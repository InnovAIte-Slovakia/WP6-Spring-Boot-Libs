package com.gratex.bl.read

import com.gratex.bl.database.{AbstractPathInfo, PathInfo}
import com.gratex.bl.read.AutoDataReader.Settings
import groovy.lang
import org.apache.commons.csv.CSVFormat
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.*

import java.io.{File, FileInputStream, InputStreamReader}
import java.nio.charset.Charset
import java.util
import java.util.Collections
import java.util.function.{Consumer, Predicate}

class XlsxTest extends AnyFunSuite with should.Matchers {

  test("testCsv"){

    val i = new InputStreamReader(new FileInputStream(new File("src/test/resources/test.csv")), "UTF-8")

    val f = CSVFormat.DEFAULT.withDelimiter(';').withFirstRecordAsHeader()

    val r = new CsvReader(i, f, new AbstractPathInfo{
      override def getModelPathInfo(paths: util.List[String]): PathInfo = null
      override def getSubCollection(paths: util.List[String]): lang.Tuple2[String, String] = null
      override def localized(paths: util.List[String]): String = null
      override def getEntityId: String = null
      override def isReference(paths: util.List[String]): Boolean = false
      override def getReference(paths: util.List[String]): lang.Tuple2[String, String] = null
      override def isSubCollection(paths: util.List[String]): Boolean = false
      override def mapColumn(columnName: String): util.List[String] = Collections.singletonList(columnName)
      override def isArray(paths: util.List[String]): Boolean = false
      override def getType(paths: util.List[String]): PathInfo.Type = PathInfo.Type.String
      override def getSchema: String = null
    })

    r.forEach(new Consumer[java.util.Map[String, Object]] {
      override def accept(t: util.Map[String, Object]): Unit = {
        println(t)
      }
    })

    r.close()
  }

  test("testXlsx"){
    val r = new XlsxReader(new File("src/test/resources/facultative.xlsx"), new AbstractPathInfo{
      override def getModelPathInfo(paths: util.List[String]): PathInfo = null
      override def isSubCollection(paths: util.List[String]): Boolean = false
      override def getSubCollection(paths: util.List[String]): lang.Tuple2[String, String] = null
      override def getEntityId: String = null
      override def localized(paths: util.List[String]): String = null
      override def isReference(paths: util.List[String]): Boolean = false
      override def getReference(paths: util.List[String]): lang.Tuple2[String, String] = null
      override def mapColumn(columnName: String): util.List[String] = Collections.singletonList(columnName)
      override def isArray(paths: util.List[String]): Boolean = false
      override def getType(paths: util.List[String]): PathInfo.Type = {
        if(paths.size() == 1 && paths.get(0) == "Expire on") PathInfo.Type.Date
        else PathInfo.Type.String
      }
      override def getSchema: String = null
    })

    r.forEach(new Consumer[java.util.Map[String, Object]] {
      override def accept(t: util.Map[String, Object]): Unit = {
        println(t)
      }
    })

    r.close()
  }

  test("testXlsx2"){
    val r = new XlsxReader(new File("src/test/resources/MEImport-USK-regresne_pohladavky_9.2021-d.xlsx"), new AbstractPathInfo{
      override def isSubCollection(paths: util.List[String]): Boolean = false
      override def getSubCollection(paths: util.List[String]): lang.Tuple2[String, String] = null
      override def getModelPathInfo(paths: util.List[String]): PathInfo = null
      override def getEntityId: String = null
      override def localized(paths: util.List[String]): String = null
      override def isReference(paths: util.List[String]): Boolean = false
      override def getReference(paths: util.List[String]): lang.Tuple2[String, String] = null
      override def mapColumn(columnName: String): util.List[String] = Collections.singletonList(columnName)
      override def isArray(paths: util.List[String]): Boolean = false
      override def getType(paths: util.List[String]): PathInfo.Type = {
        if(paths.size() == 1 && paths.get(0) == "Expire on") PathInfo.Type.Date
        else if(paths.size() == 1 && paths.get(0) == "Covered from") PathInfo.Type.Date
        else if(paths.size() == 1 && paths.get(0) == "Covered to") PathInfo.Type.Date
        else if(paths.size() == 1 && paths.get(0) == "Accounting period") PathInfo.Type.Date
        else PathInfo.Type.String
      }
      override def getSchema: String = null
    })

    var c = 0

    val x = r.findFirst(new Predicate[java.util.Map[String, Object]] {
      override def test(t: util.Map[String, Object]): Boolean = {
        println(t)
        c += 1
        c == 2
      }
    })

    r.close()

    println(x)
  }

  test("testXlsx3"){
    val r = new XlsxReader(new File("src/test/resources/MEImport-USK-regresne pohladavky 9.2021 - d.xlsx"), new AbstractPathInfo{
      override def isSubCollection(paths: util.List[String]): Boolean = false
      override def getSubCollection(paths: util.List[String]): lang.Tuple2[String, String] = null
      override def getEntityId: String = null
      override def localized(paths: util.List[String]): String = null
      override def isReference(paths: util.List[String]): Boolean = false
      override def getReference(paths: util.List[String]): lang.Tuple2[String, String] = null
      override def getModelPathInfo(paths: util.List[String]): PathInfo = null
      override def mapColumn(columnName: String): util.List[String] = Collections.singletonList(columnName)
      override def isArray(paths: util.List[String]): Boolean = false
      override def getType(paths: util.List[String]): PathInfo.Type = {
        if(paths.size() == 1 && paths.get(0) == "Expire on") PathInfo.Type.Date
        else if(paths.size() == 1 && paths.get(0) == "Covered from") PathInfo.Type.Date
        else if(paths.size() == 1 && paths.get(0) == "Covered to") PathInfo.Type.Date
        else if(paths.size() == 1 && paths.get(0) == "Accounting period") PathInfo.Type.Date
        else PathInfo.Type.String
      }
      override def getSchema: String = null
    })

    r.forEach(new Consumer[java.util.Map[String, Object]] {
      override def accept(t: util.Map[String, Object]): Unit = {
        println(t)
      }
    })

    r.close()
  }

  test("XSSFReader"){
    val r = new XSSFReader(new File("src/test/resources/facultative.xlsx"), new AbstractPathInfo{
      override def isSubCollection(paths: util.List[String]): Boolean = false
      override def getSubCollection(paths: util.List[String]): lang.Tuple2[String, String] = null
      override def getEntityId: String = null
      override def getModelPathInfo(paths: util.List[String]): PathInfo = null
      override def localized(paths: util.List[String]): String = null
      override def isReference(paths: util.List[String]): Boolean = false
      override def getReference(paths: util.List[String]): lang.Tuple2[String, String] = null
      override def mapColumn(columnName: String): util.List[String] = Collections.singletonList(columnName)
      override def isArray(paths: util.List[String]): Boolean = false
      override def getType(paths: util.List[String]): PathInfo.Type = {
        if(paths.size() == 1 && paths.get(0) == "Expire on") PathInfo.Type.Date
        else PathInfo.Type.String
      }
      override def getSchema: String = null
    })

    r.forEach(new Consumer[java.util.Map[String, Object]] {
      override def accept(t: util.Map[String, Object]): Unit = {
        println(t)
      }
    })

    r.close()
  }

  test("testAuto"){
    val f = CSVFormat.DEFAULT.withDelimiter(';').withFirstRecordAsHeader()

    for(e <- Set("xlsx", "csv")) {

      val r = new AutoDataReader(new File("src/test/resources/test."+e), new Settings(f),
        new AbstractPathInfo {
          override def getSubCollection(paths: util.List[String]): lang.Tuple2[String, String] = null
          override def getEntityId: String = null
          override def localized(paths: util.List[String]): String = null
          override def isReference(paths: util.List[String]): Boolean = false
          override def getModelPathInfo(paths: util.List[String]): PathInfo = null
          override def getReference(paths: util.List[String]): lang.Tuple2[String, String] = null
          override def isSubCollection(paths: util.List[String]): Boolean = false
          override def mapColumn(columnName: String): util.List[String] = Collections.singletonList(columnName)
          override def isArray(paths: util.List[String]): Boolean = false
          override def getType(paths: util.List[String]): PathInfo.Type = PathInfo.Type.String
          override def getSchema: String = null
      })

      r.forEach(new Consumer[java.util.Map[String, Object]] {
        override def accept(t: util.Map[String, Object]): Unit = {
          println(t)
        }
      })

      r.close()
    }
  }

}
