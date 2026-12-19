package org.gtx.config.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Utils {

    public static List<String> emptyPath(){
        return Collections.emptyList();
    }

    public static List<String> combinePath(List<String> p, List<String> c){
        List<String> r = new ArrayList<>(p.size()+((c.size()+1)/2));
        r.addAll(p);
        for(int i = 0; i < c.size(); i+=2) r.add(c.get(i));
        return r;
    }

	public static String pathValue(List<String> elements){
		StringBuilder sb = new StringBuilder();
		for(String s : elements) sb.append(s);
		return sb.toString();
	}
	
	public static String str(String s){
		if(s.startsWith("\"")&&s.endsWith("\"")){
			StringBuilder sb = new StringBuilder();
			boolean esc = false;
			for(int i = 1; i < s.length() - 1; i++){
				char c = s.charAt(i);
				if(esc){
					esc = false;
					sb.append(c);
				}else{
					if(c == '\\') esc = true;
					else sb.append(c);
				}
			}
			return sb.toString();
		}else if(s.startsWith("'")&&s.endsWith("'")){
			StringBuilder sb = new StringBuilder();
			
			boolean esc = false;
			boolean or = false;
			for(int i = 1; i < s.length() - 1; i++){
				char c = s.charAt(i);
				if(esc){
					esc = false;
					sb.append(c);
				}else{
					if(c == '\\'){ 
						esc = true;
						or = true;
					}else{						
						switch(c){
							case '\r' : break; // ignore	
							case '\n' :
								sb.append(c);
								or = false;
								break;
							case '|' :
								or = true;
								break;								
							case ' ': case '\t' :
								if(or) sb.append(c);
								break;
							default :
								sb.append(c);
								or = true;
						}
					}
				}
			}
			
			String r = sb.toString();
			if(r.startsWith("\n")) r = r.substring(1);
			if(r.endsWith("\n")) r = r.substring(0, r.length()-1);
			return r;
		}
		return s;
	}
	
}
