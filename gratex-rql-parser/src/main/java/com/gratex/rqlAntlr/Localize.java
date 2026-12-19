package com.gratex.rqlAntlr;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.Properties;

public class Localize {
    private static final Logger logger = LoggerFactory.getLogger(Localize.class);
    private static final Properties properties = new Properties();

    static {

        try {
            InputStream is = Localize.class.getResourceAsStream("/localize.properties");
            if(is != null) {
                properties.load(is);
                is.close();
            }
        }catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    public static String localize(String code, String def) {
        String s = properties.getProperty(code);
        if(s != null) return s;
        return def;
    }

}