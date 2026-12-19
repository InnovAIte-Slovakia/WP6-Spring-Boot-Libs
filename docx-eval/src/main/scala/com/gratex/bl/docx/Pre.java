package com.gratex.bl.docx;

import groovy.xml.XmlUtil;

public class Pre {

    public static String pre(String in){
        if(in == null) return null;
        return "<html><body>"+ XmlUtil.escapeXml(in).replace("\n", "<br>") +"</body></html>";
    }

}
