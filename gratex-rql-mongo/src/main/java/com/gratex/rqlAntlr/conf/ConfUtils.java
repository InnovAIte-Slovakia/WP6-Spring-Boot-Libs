package com.gratex.rqlAntlr.conf;

import com.gratex.rqlAntlr.mongo.spring.RqlMongoConfigurationSupport;
import jakarta.servlet.http.HttpServletRequest;

public class ConfUtils {

	public static boolean count(HttpServletRequest request){
		if(request == null) return RqlMongoConfigurationSupport.SUPPORT().count();
		String h = request.getHeader("X-Count");
		if(h == null || h.isEmpty()) return RqlMongoConfigurationSupport.SUPPORT().count();
		return Boolean.parseBoolean(h);
	}
	
  public static String rqlTemplate(String template, String queryString){
    if(template.contains("{query}")) return template.replace("{query}", queryString);
    return "("+template+")&("+queryString+")";
  }

}
