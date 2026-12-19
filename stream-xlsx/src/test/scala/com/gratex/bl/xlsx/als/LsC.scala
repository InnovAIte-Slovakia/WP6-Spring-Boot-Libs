package com.gratex.bl.xlsx.als

import org.apache.poi.ss.usermodel.CellType
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.junit.jupiter.api.Test
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.*

class LsC {

  @Test
  def test() = {
    // skip
  }

  def test2() = {
    new XSSFWorkbook(this.getClass.getResourceAsStream("/als/LS_C.xlsx"))| { wb =>
      val sh = wb.getSheet("LS")

      def textValue(row:Int, col:Int) = {
        val c = sh.getRow(row).getCell(col)
        c.getCellType match {
          case CellType.STRING =>
            val s = c.getStringCellValue
            if(s == null) null else s.trim
          case _ => null
        }
      }

      assert(textValue(7, 0) == "Názov komodity")
      assert(textValue(7, 1) == "Financovanie za rok 2018")

      assert(textValue(17, 0) == "Názov komodity")
      assert(textValue(17, 1) == "Financovanie za rok 2017")

      val rNm = Seq("Stroje a priemyselné zariadenia a IT*", "Nákladné vozidlá, ťahače, prívesy", "Osobné a úžitkové automobily",
        "Lode, lietadlá, železničné vozidlá", "Spolu hnuteľné veci", "Nehnuteľné veci", "Celkový objem obchodov").zipWithIndex

      for(i <- rNm) assert(textValue(9 + i._2, 0) == i._1)

      for(i <- rNm) assert(textValue(19 + i._2, 0) == i._1)

      for(r <- 1 to 12) assert(textValue(8, r) == r+"/2018")
      for(r <- 1 to 12) assert(textValue(18, r) == r+"/2017")
    }
  }

}
