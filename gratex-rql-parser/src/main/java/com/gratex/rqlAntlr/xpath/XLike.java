package com.gratex.rqlAntlr.xpath;

import java.text.Normalizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class XLike extends Like{
	
	private Func<String> transform = null;
	
	static Func<String> lc = new Func<String>() {					
		@Override
		public String call(String t) {
			if(t == null) return null;
			return stripAccents(t.toLowerCase());
		}
	};
	
	static Func<String> uc = new Func<String>() {					
		@Override
		public String call(String t) {
			if(t == null) return null;
			return stripAccents(t.toUpperCase());
		}
	};
	
	static Func<String> c = new Func<String>() {					
		@Override
		public String call(String t) {
			if(t == null) return null;
			return stripAccents(t);
		}
	};
	
	static Func<String> l = new Func<String>() {					
		@Override
		public String call(String t) {
			if(t == null) return null;
			return t.toLowerCase();
		}
	};
	
	static Func<String> u = new Func<String>() {					
		@Override
		public String call(String t) {
			if(t == null) return null;
			return t.toUpperCase();
		}
	};
	
	static Pattern InCombiningDiacriticalMarks = Pattern.compile("[\\p{InCombiningDiacriticalMarks}]"); //.matcher(this).replaceAll(replacement);
	
	public static String stripAccents(String s){
	    s = Normalizer.normalize(s, Normalizer.Form.NFD);
	    return InCombiningDiacriticalMarks.matcher(s).replaceAll("");
	}
	
	public XLike(String xPath, String value, String opt) {
		super(xPath, value);
		if("lc".equals(opt)) transform = lc;
		else if("uc".equals(opt)) transform = uc;
		else if("c".equals(opt)) transform = c;
		else if("u".equals(opt)) transform = u;
		else if("l".equals(opt)) transform = l;
	}
	
	private Pattern pt = null;

	protected Pattern createPattern(String v){
		return Pattern.compile(value, Pattern.CASE_INSENSITIVE);
	}

	@Override
	protected boolean matches(String v) {
		if(transform != null) v = transform.call(v);
		
		if(pt == null) {
			pt = createPattern(value);
		}

		Matcher m = pt.matcher(v);
		return m.find();
	}

}
