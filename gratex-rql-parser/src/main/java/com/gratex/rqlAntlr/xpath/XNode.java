package com.gratex.rqlAntlr.xpath;

import com.gratex.rqlAntlr.spring.RqlWebMvcConfigurationSupport;
import org.apache.commons.jxpath.JXPathContext;

import java.util.regex.Pattern;

public abstract class XNode implements Comparable<XNode>{
	
	public static final int TRANSFORM = 1;
	public static final int OBJECT_SORT = 2;
	public static final int MODIFY = 3;	
	public static final int EXTRACT = 4;
	public static final int GROUP = 5;
	public static final int SORT = 6;
	
	protected abstract int order();
	
	public abstract boolean simple();
	
	private static final Pattern simple = Pattern.compile("[a-zA-Z0-9_]+");
	
	protected static boolean isSimple(String xPath){
		return simple.matcher(xPath).matches();
	}
	
	protected static JXPathContext get(JXPathContext c, Object o){
		if(c != null) {
			return c;
		}
		JXPathContext tmp = JXPathContext.newContext(XContext.sharedContext, o);
		tmp.setLenient(true);
		return tmp;
	}
	
	//public abstract Object apply(Object o);
	public abstract Object apply(JXPathContext c, Object o);

	public Object apply(Object o){
		return apply(null, o);
	}
	
	@Override
	public int compareTo(XNode o) {
		return Integer.compare(order(), o.order());
	}
	
	protected RqlWebMvcConfigurationSupport supprt = RqlWebMvcConfigurationSupport.SUPPORT();
	
	protected Object xConvert(Object o){
		if(o == null) {
			return null;
		}
		return supprt.xConvert(o);
	}
	
}
