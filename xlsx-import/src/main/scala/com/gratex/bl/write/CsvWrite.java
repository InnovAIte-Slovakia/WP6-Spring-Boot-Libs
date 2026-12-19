package com.gratex.bl.write;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;

import java.io.IOException;
import java.util.List;

public class CsvWrite implements DataWrite{

    final CSVFormat format;
    final Appendable out;
    CSVPrinter printer;

    public CsvWrite(CSVFormat format, Appendable out) {
        this.format = format;
        this.out = out;
    }

    @Override
    public void header(String name, List<HeaderColumn> data) {
        String[] header = new String[data.size()];
        for(int i = 0; i < header.length; i++){
            header[i] = data.get(i).name;
        }
        try {
            printer = new CSVPrinter(out, format.withHeader(header));
        }catch (IOException exc){
            throw new RuntimeException(exc.getMessage(), exc);
        }
    }

    @Override
    public void write(List<Object> data) {
        if(printer == null){
            throw new IllegalStateException("header not set");
        }
        try {
            printer.printRecord(data);
        }catch (IOException exc){
            throw new RuntimeException(exc.getMessage(), exc);
        }
    }

    @Override
    public void close() throws IOException {
        if(printer != null) printer.close();
    }
}
