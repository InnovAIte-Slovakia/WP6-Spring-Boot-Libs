package com.gratex.bl.docx;

//import com.gratex.opentracing.TracerX;

import java.io.InputStream;
import java.io.OutputStream;

public class Docx2Pdf {

    final String server;

    final String user;
    final String pass;

    public Docx2Pdf(String server, String user, String pass) {
        this.server = server;
        this.user = user;
        this.pass = pass;
    }

    private static final Object lock = new Object();
    private static volatile long lastReset = 0;

    public void restart(){
        synchronized (lock) {
            try {
                HttpDocx2Pdf.restart(server, "8081");
                try {
                    //Metrics.span("sleep").addEvent(""+10000);
                    Thread.sleep(10000);
                }catch (Exception exc){
                    throw new RuntimeException(exc.getMessage(), exc);
                }
            }catch (Exception exc){
                long l = lastReset;
                long t = System.currentTimeMillis();
                if(user != null && pass != null && (t - l > 1000 * 60 * 15) ){
                    lastReset = t;
                    new Thread(() -> {
                        try {
                            HttpDocx2Pdf.restart(server, "8082");
                            HttpDocx2Pdf.restart(server, user, pass);
                        } catch (Exception ex) {
                            JodConverter.logger.error(ex.getMessage(), ex);
                        }
                    }).start();
                }
                throw exc;
            }
        }
    }

    public void convert(InputStream in, String format, int len, OutputStream out, JodConverter jc){
        HttpDocx2Pdf.apply(server, format, in, len, out, jc);
    }
}
