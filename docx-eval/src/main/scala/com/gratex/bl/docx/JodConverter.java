package com.gratex.bl.docx;

import org.apache.commons.io.IOUtils;
import org.artofsolving.jodconverter.OfficeDocumentConverter;
import org.artofsolving.jodconverter.document.DefaultDocumentFormatRegistry;
import org.artofsolving.jodconverter.office.DefaultOfficeManagerConfiguration;
import org.artofsolving.jodconverter.office.ExternalOfficeManager;
import org.artofsolving.jodconverter.office.OfficeManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.concurrent.Callable;
import com.gratex.bl.config.el.ElValueFn;

/** new JodConverter().convert("docx", ..., "pdf", ...) */
public class JodConverter{
    public static final Logger logger = LoggerFactory.getLogger(JodConverter.class);

    Callable<OfficeManager> officeManager;

    private static final Object lock = new Object();
    boolean sync = false;

    public JodConverter(){
        this(null);
    }

    private static String getSysProp(String prop){
        String p = System.getenv(prop);
        if(p == null || p.isEmpty()){
            p = System.getProperty(prop);
        }
        if(p != null && !p.isEmpty()){
            p = ElValueFn.decode(p);
        }
        return p;
    }

    String docx2pdf;

    String docx2pdfUser;
    String docx2pdfPass;

    public JodConverter(Callable<OfficeManager> officeManager) {
        String tpe = getSysProp("office.converter.type");
        if(tpe != null && !tpe.isEmpty()) {
            if("LIBRE-SERVER".equals(tpe)){
                String p = getSysProp("svccli.libre.docx2pdf.accept.string");
                if(p != null && !p.isEmpty()) System.setProperty("office.acceptString", p);

                p = getSysProp("svccli.libre.docx2pdf.connect.string");
                if(p != null && !p.isEmpty()) System.setProperty("office.connectString", p);

                System.setProperty("office.docx2pdf", "");
            }else if("MSOFFICE-SERVER".equals(tpe)){
                String p = getSysProp("svccli.msoffice.docx2pdf.endpoint");
                if(p != null && !p.isEmpty()) System.setProperty("office.docx2pdf", p);

                String pu = getSysProp("svccli.msoffice.docx2pdf.user");
                if(pu != null && !pu.isEmpty()) System.setProperty("office.docx2pdf.user", pu);

                String pp = getSysProp("svccli.msoffice.docx2pdf.pass");
                if(pp != null && !pp.isEmpty()) System.setProperty("office.docx2pdf.pass", pp);

                System.setProperty("office.acceptString", "");
                System.setProperty("office.connectString", "");
            }
        }

        docx2pdf = getSysProp("office.docx2pdf");
        if(docx2pdf != null && docx2pdf.trim().isEmpty()) docx2pdf = null;

        if(docx2pdf == null) {
            if (officeManager == null) {
                String acceptString = getSysProp("office.acceptString");
                String connectString = getSysProp("office.connectString");
                String connectOnStart = getSysProp("office.connectOnStart");

                if (acceptString == null || connectString == null || acceptString.isEmpty() || connectString.isEmpty()) {
                    sync = true;
                    this.officeManager = () -> {
                        OfficeManager man = new DefaultOfficeManagerConfiguration().buildOfficeManager();
                        man.start();
                        return man;
                    };
                } else {
                    this.officeManager = () -> {
                        OfficeManager man = new ExternalOfficeManager(acceptString, connectString, Boolean.valueOf(connectOnStart));
                        man.start();
                        return man;
                    };
                }

            } else {
                this.officeManager = officeManager;
            }
        }else {
            docx2pdfUser = getSysProp("office.docx2pdf.user");
            if(docx2pdfUser != null && docx2pdfUser.trim().isEmpty()) docx2pdfUser = null;

            docx2pdfPass = getSysProp("office.docx2pdf.pass");
            if(docx2pdfPass != null && docx2pdfPass.trim().isEmpty()) docx2pdfPass = null;

            sync = true;
            /* this.officeManager = () -> {
                OfficeManager man = new DefaultOfficeManagerConfiguration().buildOfficeManager();
                man.start();
                return man;
            }; */
        }
    }

    public void convert(String inFormat, InputStream in, String outFormat, OutputStream out){
        if(sync){
            synchronized (lock){
                doConvert(inFormat, in, outFormat, out);
            }
        }else{
            doConvert(inFormat, in, outFormat, out);
        }
    }

    private void doConvert(String inFormat, InputStream inS, String outFormat, OutputStream outS){
        doConvert(inFormat, inS, outFormat, outS, true);
    }


    public void doConvert(String inFormat, InputStream inS, String outFormat, OutputStream outS, boolean noDocx2pdf){
        if(noDocx2pdf && docx2pdf != null){
            try (InputStream in = inS; OutputStream out = outS) {
                File tmp = File.createTempFile("doc2xpdf", "docx");
                File tmpPdf = File.createTempFile("doc2xpdf", "pdf");
                try{
                    try (FileOutputStream tmpOut = new FileOutputStream(tmp)) {
                        IOUtils.copy(in, tmpOut);
                    }
                    Docx2Pdf d2 = new Docx2Pdf(docx2pdf, docx2pdfUser, docx2pdfPass);

                    try {
	                    try (FileInputStream tmpIn = new FileInputStream(tmp);
	                         FileOutputStream tmpOut = new FileOutputStream(tmpPdf)) {
		                    d2.convert(tmpIn, inFormat, (int) tmp.length(), tmpOut, this);
	                    }
	                    if (tmpPdf.length() == 0) throw new RuntimeException("conversion failed");
                    }catch (Exception exc){
                        try {
                            d2.restart();

                            // try again
                            try (FileInputStream tmpIn = new FileInputStream(tmp);
                                 FileOutputStream tmpOut = new FileOutputStream(tmpPdf)) {
                                d2.convert(tmpIn, inFormat, (int) tmp.length(), tmpOut, this);
                            }
                            if (tmpPdf.length() == 0) throw new RuntimeException("conversion failed");
                        } catch (Exception inExc) {
                            logger.error(inExc.getMessage(), inExc);
                            throw exc;
                        }
                    }

                    try (FileInputStream tmpIn = new FileInputStream(tmpPdf)) {
                        IOUtils.copy(tmpIn, out);
                    }
                }finally {
                    tmp.delete();
                    tmpPdf.delete();
                }
            }catch (Exception exc){
                throw new RuntimeException(exc);
            }
        }else {
            OfficeManager man = null;

            try (InputStream in = inS; OutputStream out = outS) {
                man = officeManager.call();

                OfficeDocumentConverter converter = new OfficeDocumentConverter(man, new DefaultDocumentFormatRegistry());
                converter.convert(in, out, inFormat, outFormat);
            } catch (Exception exc) {
                throw new RuntimeException(exc);
            } finally {
                if (man != null) man.stop();
            }
        }
    }

}
