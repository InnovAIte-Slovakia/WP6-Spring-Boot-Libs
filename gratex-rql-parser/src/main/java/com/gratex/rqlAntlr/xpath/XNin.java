package com.gratex.rqlAntlr.xpath;

import org.apache.commons.jxpath.JXPathContext;

import java.util.List;

public class XNin extends NinIn{
	
	public XNin(String nm, List values) {
		super(nm, values);
	}

	@Override
	public Object apply(JXPathContext inC, Object o) {
		Object v = getValue(inC, o);
		
		for(Object vals : values){
			Object val = vals;
			
			if(v == null){
				
				if(val instanceof XBuilder.TypedValue tmp){

                    if(tmp.getType() == null) {
						val = tmp.getString();
					} else {
						val = tmp.get();
					}
				}
				
				if(val == null || ( (val instanceof String) && ( (String)val).isEmpty() ) ) {
					return null;
				}
			}else{
				
				if(val instanceof XBuilder.TypedValue tmp){

                    if(v instanceof String && tmp.getType() == null) {
						val = tmp.getString();
					} else {
						val = tmp.get();
					}
				}
				
				if(compare(val, v)) {
					return null;
				}
			}
		}
		
		return o;
	}

}
