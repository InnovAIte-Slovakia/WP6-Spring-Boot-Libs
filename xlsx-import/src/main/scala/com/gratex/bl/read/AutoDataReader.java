package com.gratex.bl.read;

import com.gratex.bl.database.PathInfo;
import org.apache.commons.csv.CSVFormat;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.function.Predicate;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class AutoDataReader  implements DataReader{

    public static class Settings{
        CSVFormat format = CSVFormat.DEFAULT;
        Charset charset = StandardCharsets.UTF_8;

        TypeConverter typeConverter = TypeConverterConfig.typeConverter();

        public Settings() {
        }

        public Settings(CSVFormat format) {
            this.format = format;
        }

        public Settings(Charset charset) {
            this.charset = charset;
        }

        public Settings(CSVFormat format, Charset charset) {
            this.format = format;
            this.charset = charset;
        }

        public Settings typeConverter(TypeConverter a){
            if(a == null) throw new NullPointerException("TypeConverter is null");
            typeConverter = a;
            return this;
        }

        public Settings format(CSVFormat a){
            if(a == null) throw new NullPointerException("CSVFormat is null");
            format = a;
            return this;
        }

        public Settings charset(Charset a){
            if(a == null) throw new NullPointerException("Charset is null");
            charset = a;
            return this;
        }
    }

    final File f;
    final Settings s;

    final PathInfo pi;

    public AutoDataReader(File f, PathInfo pi) {
        this(f, new Settings(), pi);
    }

    public AutoDataReader(File f, Settings s, PathInfo pi) {
        if(f == null) throw new NullPointerException("File is null");
        if(s == null) throw new NullPointerException("Settings is null");
        if(pi == null) throw new NullPointerException("PathInfo is null");

        this.f = f;
        this.s = s;
        this.pi = pi;
    }

    boolean isXlsx(){
        ZipFile zf = null;
        try{
            zf = new ZipFile(f);

            ZipEntry e = zf.getEntry("xl/workbook.xml");
            if(e != null){
                return true;
            }

        }catch(Exception exc){
            // ignore
        }finally{
            if(zf != null) {
                try {
                    zf.close();
                }catch (Exception exc){
                    // ignore
                }

            }
        }

        return false;
    }

    @Override
    public Map<String, Object> findFirst(final Predicate<? super Map<String, Object>> block) {
        if(isXlsx()){
            try(XlsxReader r = new XlsxReader(f, pi, s.typeConverter)) {
                return r.findFirst(block);
            } catch (Exception e) {
                throw new RuntimeException(e.getMessage(), e);
            }
        }else{
            try(FileInputStream fi = new FileInputStream(f);
                    InputStreamReader ir = new InputStreamReader(fi, s.charset);
                    CsvReader r = new CsvReader(ir, s.format, pi, s.typeConverter)) {
                return r.findFirst(block);
            } catch (Exception e) {
                throw new RuntimeException(e.getMessage(), e);
            }
        }
    }

    @Override
    public void close() throws IOException {}
}
