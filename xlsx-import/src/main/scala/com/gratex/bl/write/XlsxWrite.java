package com.gratex.bl.write;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.xssf.streaming.SXSSFCell;
import org.apache.poi.xssf.streaming.SXSSFRow;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

public class XlsxWrite implements DataWrite{

    final OutputStream out;

    final SXSSFWorkbook workbook;
    final CellStyle s;
    final String overrideSheetName;

    public XlsxWrite(OutputStream out) {
        this(out, null);
    }
    
    public XlsxWrite(OutputStream out, String overrideSheetName) {
        this.out = out;
        this.overrideSheetName = overrideSheetName;
        
        workbook = new SXSSFWorkbook();

        s = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        s.setFont(font);
    }

    List<HeaderColumn> data;
    SXSSFSheet sheet;

    int sheetNo = 1;

    @Override
    public void header(String name, List<HeaderColumn> data) {
        this.data = data;

        // to be backwards compatible we need to write it like this, otherwise we would use overrideSheetName as normal
        var sheetName = overrideSheetName != null ? overrideSheetName : name;
        sheet = workbook.createSheet(sheetName != null ? sheetName : "Sheet "+sheetNo);
        sheet.trackAllColumnsForAutoSizing();

        sheetNo ++;
        row = 1;

        SXSSFRow r = sheet.createRow(0);

        for(int i = 0; i < data.size(); i++){
            HeaderColumn h = data.get(i);
            if(h.width > 0 ){
                sheet.setColumnWidth(i, h.width);
            }

            SXSSFCell c = r.createCell(i);
            c.setCellValue(h.name);
            c.setCellStyle(s);
        }
    }


    int row = 1;

    Convert conv = new Convert();

    @Override
    public void write(List<Object> data) {
        SXSSFRow r = sheet.createRow(row);
        for(int i = 0; i < data.size(); i++){
            Object d = data.get(i);
            if(d != null) {
                SXSSFCell c = r.createCell(i);
                conv.apply(c, d, this.data.get(i).format);
            }
        }

        row ++;
    }

    @Override
    public void close() throws IOException {
        try {
            for(int i = 0; i < data.size(); i++) {
                sheet.autoSizeColumn(i);
            }
            workbook.write(out);
        }finally {
            workbook.close();
        }
    }
}
