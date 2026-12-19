package com.gratex.bl.read;

import com.gratex.bl.database.PathInfo;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.CellValue;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Map;
import java.util.function.Predicate;

public class XSSFReader implements DataReader {

  protected final PathInfo pathInfo;

  protected final TypeConverter typeConverter;

  //    File file;
  protected File tempFile = null;

  public XSSFReader(InputStream in, PathInfo pathInfo) throws IOException, InvalidFormatException {
    this(in, pathInfo, TypeConverterConfig.typeConverter());
  }

  public XSSFReader(InputStream in, PathInfo pathInfo, TypeConverter typeConverter) throws IOException, InvalidFormatException {
    this.pathInfo = pathInfo;
    this.typeConverter = typeConverter;

    tempFile = File.createTempFile("XlsxReader", "xlsx");
    try(FileOutputStream out = new FileOutputStream(tempFile)) {
      IOUtils.copy(in, out);
    }finally {
      in.close();
    }

    wb = new XSSFWorkbook(tempFile);
  }

  public XSSFReader(File file, PathInfo pathInfo) throws InvalidFormatException, IOException {
    this(file, pathInfo, TypeConverterConfig.typeConverter());
  }

  public XSSFReader(File file, PathInfo pathInfo, TypeConverter typeConverter) throws InvalidFormatException , IOException{
//        this.file = file;
    this.pathInfo = pathInfo;
    this.typeConverter = typeConverter;
    wb = new XSSFWorkbook(file);
  }

  protected XSSFWorkbook wb;

  protected FormulaEvaluator evaluator;

  protected Object evaluateCell(XSSFCell c){
    switch (c.getCellType()){
      case STRING:
        return c.getStringCellValue();
      case BOOLEAN:
        return c.getBooleanCellValue();
      case NUMERIC:
        if( DateUtil.isCellDateFormatted(c) ){
          return DateUtil.getJavaDate(c.getNumericCellValue(), false);
        }
        return c.getNumericCellValue();
      case FORMULA:
        CellValue cv = evaluator.evaluate(c);
        switch (cv.getCellType()){
          case STRING:
            return cv.getStringValue();
          case NUMERIC:
            if( DateUtil.isCellDateFormatted(c) ){
              return DateUtil.getJavaDate(cv.getNumberValue(), false);
            }
            return cv.getNumberValue();
          case BOOLEAN:
            return cv.getBooleanValue();
        }
    }

    return null;
  }

  protected DataFormatter formatter = new DataFormatter();

  protected boolean filterOut(XSSFRow row){
    return row == null;
  }

  @Override
  public Map<String, Object> findFirst(final Predicate<? super Map<String, Object>> block) {
    evaluator = wb.getCreationHelper().createFormulaEvaluator();

    XSSFSheet s = wb.getSheetAt(0);

    ArrayList<String> header = new ArrayList<>();

    for(int r = s.getFirstRowNum(); r <= s.getLastRowNum(); r++){
      XSSFRow row = s.getRow(r);
      if(filterOut(row)){
        continue;
      }
      if(header.isEmpty()){
        for(int i = 0; i <= row.getLastCellNum(); i++){
          XSSFCell c = row.getCell(i);
          if(c == null) continue;

          Object x = evaluateCell(c);
          if(x != null) header.add(x.toString());
        }
      }else{
        Map<String, Object> map = pathInfo.createMap();
        for(int i = 0; i < header.size(); i++){
          XSSFCell c = row.getCell(i);
          if(c == null) continue;
          Object vo = evaluateCell(c);
          String nm = header.get(i);

          Object vf = null;
          if(vo instanceof Date) {
              vf = vo;
          }else if(vo instanceof Double && pathInfo.getType(Collections.singletonList(nm)) == PathInfo.Type.String) {
              double d = (Double) vo;
              long l = ((Double)d).longValue();
              if(d == l){
                  vo = l;
                  vf = ""+l;
              }
          }else if(vo != null){
            processCellDataFormat(c);
            vf = formatter.formatCellValue(c, evaluator);
          }

          Object val = Convert.apply(nm, vf, vo, pathInfo, typeConverter, map);
          if(val != Convert.undeffined()) {
            pathInfo.put(map, nm, val);
          }else{
            undeffined(nm, vf, vo);
          }

        }
        if(block.test(map)){
          return map;
        }
      }
    }

    return null;
  }

  protected void processCellDataFormat(XSSFCell c){}

  protected void undeffined(String nm, Object vf, Object vo){}

  @Override
  public void close() throws IOException {
    wb.close();
    if(tempFile != null){
      tempFile.delete();
    }
  }
}
