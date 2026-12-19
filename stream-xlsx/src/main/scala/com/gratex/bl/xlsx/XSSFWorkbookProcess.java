package com.gratex.bl.xlsx;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;

public abstract class XSSFWorkbookProcess implements OnWrite{

    private File f;
    private FileOutputStream fos;

    @Override
    public OutputStream stream() throws Exception{
        f = Files.createTempFile("autoSizeColumn", "xlsx").toFile();
        fos = new FileOutputStream(f);
        return fos;
    }

    protected abstract void process(XSSFWorkbook w);

    @Override
    public void write(OutputStream os) throws Exception{
        try{
            fos.close();
            XSSFWorkbook w = new XSSFWorkbook(f);
            try {
                process(w);
                w.write(os);
            }finally {
                w.close();
            }
        }finally {
            os.close();
        }
    }

    @Override
    public void close() throws Exception {
        try{
            fos.close();
        }finally {
            f.delete();
        }
    }
}
