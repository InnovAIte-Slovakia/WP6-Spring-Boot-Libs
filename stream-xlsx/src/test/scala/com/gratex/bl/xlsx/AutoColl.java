package com.gratex.bl.xlsx;

import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;

public class AutoColl {

    public static void main(String[] args) throws Exception{
        XSSFWorkbook w = new XSSFWorkbook(new File("/autoColl.xlsx"));
        XSSFSheet s = w.getSheetAt(0);
        s.autoSizeColumn(0);
        s.autoSizeColumn(1);
        s.autoSizeColumn(2);

        try(FileOutputStream o = new FileOutputStream("/out.xlsx")) {
            w.write(o);
        }
    }

}
