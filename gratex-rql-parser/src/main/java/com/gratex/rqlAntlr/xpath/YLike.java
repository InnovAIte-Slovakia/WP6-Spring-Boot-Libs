package com.gratex.rqlAntlr.xpath;

import java.util.Arrays;
import java.util.HashSet;

public class YLike extends XLike{

	private final static HashSet<Character> spec = new HashSet<>(Arrays.asList('\\', '[', ']', '^', '-', '&', '.', '$', '{', '}', '+', ',', '|', '(', ')', ':', '=', '<', '>', '!' ));

	public static String unEscape(String s){
		StringBuilder sb = new StringBuilder();

		boolean multy = false;

		for(char c : s.toCharArray()){
			if(multy){
				sb.append(c);
				multy = false;
			}else {
				if (c == '\\') {
					multy = true;
				}else{
					sb.append(c);
					multy = false;
				}
			}
		}

		return sb.toString();
	}

	public static String escape(String s){
		StringBuilder sb = new StringBuilder();

		boolean multy = false;

		for(char c : s.toCharArray()){
			if(c == '?'){
				sb.append('.');
				multy = false;
			}else if(c == '*'){
				if(!multy) sb.append(".*");
				multy = true;
			}else if(spec.contains(c)){
				sb.append('\\').append(c);
				multy = false;
			}else{
				sb.append(c);
				multy = false;
			}
		}

		return sb.toString();
	}

	public YLike(String xPath, String value) {
		super(xPath, escape(value), null);
	}

	public YLike(String xPath, String value, String opt) {
		super(xPath, escape(value), opt);
	}

}
