package com.gratex.bl.xlsx;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Map;
import java.util.function.Consumer;

/**
 * https://poi.apache.org/spreadsheet/how-to.html#sxssf
 * http://poi.apache.org/apidocs/org/apache/poi/xssf/streaming/SXSSFWorkbook.html
 */
public class StreamXlsx implements Closeable {
    private final Logger logger = LoggerFactory.getLogger(StreamXlsx.class);

    public static void apply(InputStream in, OutputStream out, Consumer<StreamXlsx> f){
        try(InputStream inc = in; StreamXlsx s = new StreamXlsx(inc); OutputStream outc = out){
            f.accept(s);
            s.write(outc);
        }catch (Exception exc){
            throw new RuntimeException((exc));
        }
    }

    private final XlsxStream s;

    public StreamXlsx(InputStream in, int cache){
        s = new XlsxStream(in, cache);
    }

    public StreamXlsx(InputStream in){
        s = new XlsxStream(in, 1000);
    }

    public ISheet sheet(int n, boolean merge, Map<String, ? extends Object> data) {
        return s.sheet(n, merge, data, null);
    }

    public ISheet sheet(int n, boolean merge, Map<String, ? extends Object> data, String sheetName) {
        return s.sheet(n, merge, data, sheetName);
    }

    public ISheet sheet(int n, Map<String, ? extends Object> data, String sheetName) {
        return s.sheet(n, false, data, sheetName);
    }

    public ISheet sheet(int n, Map<String, ? extends Object> data) {
        return s.sheet(n, false, data, null);
    }

    public ISheet sheet(int n, Map<String, ? extends Object> data, int maxRow, String sheetName) {
        return s.sheet(n, false, data, maxRow, sheetName);
    }

    public ISheet sheet(int n, Map<String, ? extends Object> data, int maxRow) {
        return s.sheet(n, false, data, maxRow, null);
    }

    private OnWrite onWrite = null;

    public void useOnWrite(final OnWrite w){
        onWrite = w;
    }

    public void write(OutputStream os){
        write(os, false);
    }

    public void write(OutputStream os, boolean eval){
        if(onWrite == null){
            s.write(os, eval);
        }else {
            try {
                s.write(onWrite.stream(), eval);
                onWrite.write(os);
            } catch (Exception e) {
                throw new RuntimeException(e.getMessage(), e);
            } finally {
                try {
                    onWrite.close();
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }
    }

    @Override
    public void close() throws IOException {
        s.close();
    }

}
