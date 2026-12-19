package com.gratex.bl.read;

import com.gratex.bl.database.PathInfo;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.Reader;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public class CsvReader implements DataReader{

    final CSVFormat format;
    final PathInfo pathInfo;
    final Reader reader;

    final TypeConverter typeConverter;

    public CsvReader(Reader reader, CSVFormat format, PathInfo pathInfo) {
        this(reader, format, pathInfo, TypeConverterConfig.typeConverter());
    }

    public CsvReader(Reader reader, CSVFormat format, PathInfo pathInfo, TypeConverter typeConverter) {
        this.typeConverter = typeConverter;
        this.format = format;
        this.reader = reader;
        this.pathInfo = pathInfo;
    }

    CSVParser parser = null;

    @Override
    public Map<String, Object> findFirst(final Predicate<? super Map<String, Object>> block) {
        try{
            parser = CSVParser.parse(reader, format);
            List<String> names = parser.getHeaderNames();
            for (CSVRecord csvRecord : parser) {
                Map<String, Object> map = pathInfo.createMap();
                for(int i = 0; i < names.size(); i++) {
                    String nm = names.get(i);
                    pathInfo.put(map, nm, csvRecord.get(i));
                }

                for(int i = 0; i < names.size(); i++){
                    String nm = names.get(i);
                    Object v = csvRecord.get(i);
                    Object val = Convert.apply(nm, v, v, pathInfo, typeConverter, map);
                    if(val != Convert.undeffined()) {
                        pathInfo.put(map, nm, val);
                    }
                }
                if(block.test(map)){
                    return map;
                }
            }
        } catch ( RuntimeException exc ) {
            throw exc;
        } catch (Exception e){
            throw new RuntimeException(e.getMessage(), e);
        }
        return null;
    }

    @Override
    public void close() throws IOException {
        if(parser != null){
            parser.close();
        }
    }
}
