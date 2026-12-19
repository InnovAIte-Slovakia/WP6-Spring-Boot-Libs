package com.gratex.bl.read;

import com.gratex.bl.database.PathInfo;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.openxml4j.opc.OPCPackage;
import org.apache.poi.ss.usermodel.BuiltinFormats;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.RichTextString;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.xssf.eventusermodel.ReadOnlySharedStringsTable;
import org.apache.poi.xssf.eventusermodel.XSSFReader;
import org.apache.poi.xssf.model.StylesTable;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFRichTextString;
import org.openxmlformats.schemas.spreadsheetml.x2006.main.CTWorkbook;
import org.openxmlformats.schemas.spreadsheetml.x2006.main.CTWorkbookPr;
import org.openxmlformats.schemas.spreadsheetml.x2006.main.WorkbookDocument;
import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class XlsxReader implements DataReader{

    final OPCPackage opcPackage;
    final PathInfo pathInfo;

    final TypeConverter typeConverter;

//    File file;
    File tempFile = null;

    public XlsxReader(InputStream in, PathInfo pathInfo) throws IOException, InvalidFormatException {
        this(in, pathInfo, TypeConverterConfig.typeConverter());
    }

    public XlsxReader(InputStream in, PathInfo pathInfo, TypeConverter typeConverter) throws IOException, InvalidFormatException {
        this.pathInfo = pathInfo;
        this.typeConverter = typeConverter;

        tempFile = File.createTempFile("XlsxReader", "xlsx");
        try(FileOutputStream out = new FileOutputStream(tempFile)) {
            IOUtils.copy(in, out);
        }finally {
            in.close();
        }

        opcPackage = OPCPackage.open(tempFile);
    }

    public XlsxReader(File file, PathInfo pathInfo) throws InvalidFormatException {
        this(file, pathInfo, TypeConverterConfig.typeConverter());
    }

    public XlsxReader(File file, PathInfo pathInfo, TypeConverter typeConverter) throws InvalidFormatException {
//        this.file = file;
        this.pathInfo = pathInfo;
        this.typeConverter = typeConverter;
        opcPackage = OPCPackage.open(file);
    }

    boolean isDate1904 = false;

    Map<String, Object> toReturn = null;

    @Override
    public Map<String, Object> findFirst(final Predicate<? super Map<String, Object>> block) {
        try {
            ReadOnlySharedStringsTable strings = new ReadOnlySharedStringsTable(this.opcPackage);
            XSSFReader xssfReader = new XSSFReader(this.opcPackage);

            try( InputStream workbookXml = xssfReader.getWorkbookData() ){
                WorkbookDocument doc = WorkbookDocument.Factory.parse(workbookXml);
                CTWorkbook wb = doc.getWorkbook();
                if(wb != null) {
                    CTWorkbookPr workbookPr = wb.getWorkbookPr();
                    if (workbookPr != null) isDate1904 = workbookPr.getDate1904();
                }
            }

            StylesTable styles = xssfReader.getStylesTable();

            XSSFReader.SheetIterator iter = (XSSFReader.SheetIterator) xssfReader.getSheetsData();
            if (iter.hasNext()) {
                try( InputStream stream = iter.next() ) {
                    //String sheetName = iter.getSheetName();
                    Consumer<CellValue> c =  new Consumer<CellValue>() {
                        final ArrayList<String> names = new ArrayList<>();
                        final ArrayList<Object> valuesOriginal = new ArrayList<>();
                        final ArrayList<Object> valuesFormated = new ArrayList<>();

                        boolean header = true;

                        @Override
                        public void accept(CellValue cellValue) {
                            if(header){
                                if(cellValue.last){
                                    header = false;
                                }else{
                                    if(cellValue.formated == null || cellValue.formated.toString().trim().isEmpty()){
                                        int i = names.size();
                                        String letter = CellReference.convertNumToColString(i);
                                        names.add("$"+letter);
                                    }else {
                                        names.add(cellValue.formated.toString());
                                    }
                                }
                            }else{
                                if(cellValue.last){

                                    boolean changed = false;

                                    Map<String, Object> map = pathInfo.createMap();
                                    //create map without conversion for later err handling
                                    for(int i = 0 ; i < names.size(); i++ ) if (i < valuesFormated.size()){
                                        String nm = names.get(i);
                                        pathInfo.put( map, nm, valuesFormated.get(i) );
                                        changed = true;
                                    }

                                    //now convert values
                                    for(int i = 0 ; i < names.size(); i++ ) if (i < valuesFormated.size()){
                                        String nm = names.get(i);
                                        Object val = Convert.apply(nm, valuesFormated.get(i), valuesOriginal.get(i) , pathInfo, typeConverter, map);
                                        if(val != Convert.undeffined()) {
                                            pathInfo.put(map, nm, val);
                                        }
                                    }

                                    if(changed) {
                                        if(block.test(map)){
                                            toReturn = map;
                                        }
                                    }

                                    valuesOriginal.clear();
                                    valuesFormated.clear();
                                }else{
                                    valuesOriginal.add(cellValue.original);
                                    valuesFormated.add(cellValue.formated);
                                }
                            }
                        }
                    };

                    processSheet(c, strings, styles, stream);
                }
            }

        } catch ( RuntimeException exc ) {
            throw exc;
        } catch (Exception exc){
            throw new RuntimeException(exc.getMessage(), exc);
        }

        return toReturn;
    }

    enum XssfDataType {
        BOOL,
        ERROR,
        FORMULA,
        INLINESTR,
        SSTINDEX,
        NUMBER,
    }

    final class CellValue{
        Object  original;
        Object  formated;
        boolean last;

        public CellValue(Object original, Object formated, boolean last) {
            this.original = original;
            this.formated = formated;
            this.last = last;
        }
    }

    private void processSheet(Consumer<CellValue> block, final ReadOnlySharedStringsTable strings, final StylesTable styles, InputStream stream) throws Exception{

        InputSource sheetSource = new InputSource(stream);
        SAXParserFactory saxFactory = SAXParserFactory.newInstance();
        SAXParser saxParser = saxFactory.newSAXParser();
        XMLReader sheetParser = saxParser.getXMLReader();
        sheetParser.setContentHandler(new DefaultHandler(){

            // Set when V start element is seen
            private boolean vIsOpen;

            // Set when cell start element is seen;
            // used when cell close element is seen.
            private XssfDataType nextDataType;

            // Used to format numeric cell values.
            private short formatIndex;
            private String formatString;
            private final DataFormatter formatter =  new DataFormatter();

            // Gathers characters as they are seen.
            private final StringBuffer value = new StringBuffer();

            private int thisColumn = -1;
            // The last column printed to the output stream
            private int lastColumnNumber = -1;

            @Override
            public void startElement(String uri, String localName, String name, Attributes attributes) throws SAXException {
                if(toReturn != null){
                    throw new StopException();
                }

                if ("inlineStr".equals(name) || "v".equals(name)) {
                    vIsOpen = true;
                    // Clear contents cache
                    value.setLength(0);
                }
                // c => cell
                else if ("c".equals(name)) {
                    // Get the cell reference
                    String r = attributes.getValue("r");
                    int firstDigit = -1;
                    for (int c = 0; c < r.length(); ++c) {
                        if (Character.isDigit(r.charAt(c))) {
                            firstDigit = c;
                            break;
                        }
                    }
                    thisColumn = nameToColumn(r.substring(0, firstDigit));

                    // Set up defaults.
                    this.nextDataType = XssfDataType.NUMBER;
                    this.formatIndex = -1;
                    this.formatString = null;
                    String cellType = attributes.getValue("t");
                    String cellStyleStr = attributes.getValue("s");
                    if ("b".equals(cellType))
                        nextDataType = XssfDataType.BOOL;
                    else if ("e".equals(cellType))
                        nextDataType = XssfDataType.ERROR;
                    else if ("inlineStr".equals(cellType))
                        nextDataType = XssfDataType.INLINESTR;
                    else if ("s".equals(cellType))
                        nextDataType = XssfDataType.SSTINDEX;
                    else if ("str".equals(cellType))
                        nextDataType = XssfDataType.FORMULA;
                    else if (cellStyleStr != null) {
                        // It's a number, but almost certainly one
                        //  with a special style or format
                        int styleIndex = Integer.parseInt(cellStyleStr);
                        XSSFCellStyle style = styles.getStyleAt(styleIndex);
                        this.formatIndex = style.getDataFormat();
                        this.formatString = style.getDataFormatString();
                        if (this.formatString == null)
                            this.formatString = BuiltinFormats.getBuiltinFormat(this.formatIndex);
                    }
                }

            }

            @Override
            public void endElement(String uri, String localName, String name)throws SAXException {
                if(toReturn != null){
                    throw new StopException();
                }

                Object original;
                Object formated;

                // v => contents of a cell
                if ("v".equals(name)) {
                    // Process the value contents as required.
                    // Do now, as characters() may be called more than once
                    switch (nextDataType) {

                        case BOOL:
                            char first = value.charAt(0);
                            original = formated = first != '0';
                            break;

                        case ERROR:
                            original = formated = "\"ERROR:" + value.toString() + '"';
                            break;

                        case FORMULA:
                            // A formula could result in a string value,
                            // so always add double-quote characters.
                            original = formated = value.toString() ;
                            break;

                        case INLINESTR:
                            // TODO: have seen an example of this, so it's untested.
                            XSSFRichTextString rtsi = new XSSFRichTextString(value.toString());
                            original = formated = rtsi.toString();
                            break;

                        case SSTINDEX:
                            String sstIndex = value.toString();
                            try {
                                int idx = Integer.parseInt(sstIndex);
                                RichTextString rtss = strings.getItemAt(idx);
                                original = formated =  rtss.getString() ;
                            }catch (NumberFormatException ex) {
                                throw  new RuntimeException("Failed to parse SST index '" + sstIndex + "': " + ex);
                            }
                            break;

                        case NUMBER:
                            String n = value.toString();
                            original = n;
                            if (this.formatString != null) {
                                double num = Double.parseDouble(n);
                                if(DateUtil.isADateFormat(this.formatIndex,this.formatString) && DateUtil.isValidExcelDate(num))
                                    formated = DateUtil.getJavaDate(num, isDate1904);
                                else
                                    formated = formatter.formatRawCellContents(num, this.formatIndex, this.formatString);                             }
                            else
                                formated = n;
                            break;

                        default:
                            original = formated = "(TODO: Unexpected type: " + nextDataType + ")";
                            break;
                    }

                    // Output after we've seen the string contents
                    // Emit commas for any fields that were missing on this row
                    for (int i = lastColumnNumber + 1; i < thisColumn; i++){
                        block.accept(new CellValue(null, null, false));
                    }

                    // Might be the empty string.
                    block.accept(new CellValue(original, formated, false));

                    // Update column
                    if (thisColumn > -1)
                        lastColumnNumber = thisColumn;

                } else if ("row".equals(name)) {


                    // We're onto a new row
                    block.accept(new CellValue( null, null, true));

                    lastColumnNumber = -1;
                }

            }

            /**
             * Captures characters only if a suitable element is open.
             * Originally was just "v"; extended for inlineStr also.
             */
            public void characters(char[] ch, int start, int length)
                    throws SAXException {
                if (vIsOpen)
                    value.append(ch, start, length);
            }

        });

        try {
            sheetParser.parse(sheetSource);
        }catch (StopException e){
            // ignore
        }
    }

    int nameToColumn(String name) {
        int column = -1;
        for (int i = 0; i < name.length(); ++i) {
            int c = name.charAt(i);
            column = (column + 1) * 26 + c - 'A';
        }
        return column;
    }

    @Override
    public void close() throws IOException {
        opcPackage.close();
        if(tempFile != null){
            tempFile.delete();
        }
    }

    static class StopException extends SAXException{

    }

}
