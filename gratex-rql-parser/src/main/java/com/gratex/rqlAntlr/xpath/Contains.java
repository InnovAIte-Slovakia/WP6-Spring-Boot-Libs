package com.gratex.rqlAntlr.xpath;

public class Contains extends XLike{

    private final static String[] spec = new String[]{ "\\", "[", "]", "^", "-", "&", ".", "$", "{", "}", "?", "+", ",", "|", "(", ")", ":", "=", "<", ">", "!" , "*"};

    public static String escape(String s){
        for(String c : spec) {
            s = s.replace(c, "\\"+c);
        }
        return s;
    }

    public Contains(String xPath, String value) {
        super(xPath, escape(value), "lc");
    }

}
