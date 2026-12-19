package com.gratex.bl.xlsx

import org.apache.poi.ss.usermodel.Row
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.*

import java.io.{File, FileOutputStream}
import scala.jdk.CollectionConverters.*

/*
  ${h1}	10.00%
  #item${a:0.00%}	$15.00	${b:[$$-409]#,##0.00;[RED]-[$$-409]#,##0.00}	2017-01-01	${c:YYYY-MM-DD}
*/
class XlsxTest extends AnyFunSuite with should.Matchers {

  test("format"){
    println( new XSSFWorkbook(new File("/abc.xlsx")).getSheetAt(0).getRow(0).getCell(0).getCellStyle.getDataFormatString )
  }

  test("ifArr"){
    val outFile = new File("/out.xlsx")
    //outFile.deleteOnExit()

    this.getClass.getResourceAsStream("/if.xlsx")|{ in =>
      val w = new StreamXlsx(in, -2)

      val s = w.sheet(0, Map("h1" -> 10).asJava)

      s.add("item", Map("descriptions" -> List(
        Map("descriptionType" -> "serviceType", "description" -> "d1").asJava,
        Map("descriptionType" -> "ine", "description" -> "d2").asJava,
        Map("descriptionType" -> "serviceType", "description" -> "d3").asJava
      ).asJava ).asJava)

      new FileOutputStream(outFile)|{ out =>
        w.write(out, true)
      }

      w.close()

    }
  }

  test("AgedDebtorsDetailedReport"){
    val outFile = new File("/out.xlsx")
    //outFile.deleteOnExit()

    this.getClass.getResourceAsStream("/AgedDebtorsDetailedReport.xlsx")|{ in =>
      val w = new StreamXlsx(in, -2)

      val s = w.sheet(0, Map("h1" -> 10).asJava)

      for(i <- 1 to 2) s.add("item", Map("Intermediary" -> 0.1, "IntermediaryName" -> 15).asJava)

      new FileOutputStream(outFile)|{ out =>
        w.write(out, true)
      }

      w.close()

    }
  }

  test("xlsx"){
    val outFile = new File("/out.xlsx")
    //outFile.deleteOnExit()

    this.getClass.getResourceAsStream("/template.xlsx")|{ in =>
      val w = new StreamXlsx(in, -2)

      val s = w.sheet(0, Map("h1" -> 10).asJava)

      for(i <- 1 to 2) s.add("item", Map("a" -> 0.1, "b" -> 15, "c" -> new FormattedValue {
        override def format = if(i == 1) "0.00" else "0"
        override def value = Integer.valueOf(10)
      }).asJava)

      new FileOutputStream(outFile)|{ out =>
        w.write(out, true)
      }

      w.close()

    }
  }

  test("FramePolicyContractPolicyReport"){
    val outFile = new File("/out.xlsx")
    //outFile.deleteOnExit()

    this.getClass.getResourceAsStream("/FramePolicyContractPolicyReport.xlsx")|{ in =>
      val w = new StreamXlsx(in)

      val s = w.sheet(0, Map("data" -> "some").asJava)
      s.add("item", Map("premium" -> "some1").asJava)
      s.add("total", Map("premium" -> "some2").asJava)

      new FileOutputStream(outFile)|{ out =>
        w.write(out)
      }

      w.close()

    }
  }


  test("reportTemplate"){
    val outFile = new File("/out.xlsx")
    //outFile.deleteOnExit()

    this.getClass.getResourceAsStream("/reportTemplate.xlsx")|{ in =>
      val w = new StreamXlsx(in)

      val s = w.sheet(0, Map("data" -> "some").asJava)

      new FileOutputStream(outFile)|{ out =>
        w.write(out)
      }

      w.close()

    }
  }

  test("BrokerStatementReport"){
    val outFile = new File("/out.xlsx")
    //outFile.deleteOnExit()

    this.getClass.getResourceAsStream("/BrokerStatementReport.xlsx")|{ in =>
      val w = new StreamXlsx(in)

      for(nn <- 0 until 2) {
        val s = w.sheet(0, Map(
          "Currency" -> s"Currency $nn",
          "DateOfStatement" -> s"DateOfStatement $nn",
          "BrokerCode" -> s"BrokerCode $nn",
          "OtherPolicies" -> s"OtherPolicies $nn"
        ).asJava, "s"+nn)

        s.add("item1", Map(
          "CompanyName" -> s"CompanyName $nn",
          "Current" -> s"Current $nn"
        ).asJava)
      }

      new FileOutputStream(outFile)|{ out =>
        w.write(out)
      }

      w.close()

    }
  }

  test("dr"){
    val outFile = new File("out.xlsx")
    //outFile.deleteOnExit()

    this.getClass.getResourceAsStream("/dr.xlsx")|{ in =>
      val w = new StreamXlsx(in, -2)

      val s = w.sheet(0, Map(DynamicRow.rowId -> new DynamicRow {
        override def apply(row: Row): Unit = {
          val c1 = row.createCell(2)
          c1.setCellStyle(row.getCell(0).getCellStyle)
          c1.setCellValue("dr1")

          val c2 = row.createCell(3)
          c2.setCellStyle(row.getCell(0).getCellStyle)
          c2.setCellValue("dr2")
        }
      }).asJava)

      for(i <- 1 to 2) s.add("item", Map("nm" -> ("item-"+i), "val" -> (15+i), DynamicRow.rowId -> new DynamicRow {
        override def apply(row: Row): Unit = {
          val cx = row.createCell(2)
          cx.setCellStyle(row.getCell(1).getCellStyle)
          cx.setCellValue("x"+i)

          val cy = row.createCell(3)
          cy.setCellStyle(row.getCell(1).getCellStyle)
          cy.setCellValue("y"+i)
        }
      }).asJava)

      new FileOutputStream(outFile)|{ out =>
        w.write(out, true)
      }

      w.close()

    }
  }

}
