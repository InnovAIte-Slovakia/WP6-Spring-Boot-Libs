package com.gratex.rqlAntlr.mongo.json;

import groovy.text.GStringTemplateEngine;
import groovy.text.Template;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** 
 * http://groovy.codehaus.org/api/groovy/text/GStringTemplateEngine.html 
 * http://groovy.codehaus.org/Groovy+Templates
 */
public class OutTemplate {

  private final Template template;
	
	public OutTemplate(String tmpl){
		try {
      GStringTemplateEngine engine = new GStringTemplateEngine();
      template = engine.createTemplate(load(tmpl));
		} catch (Exception e) { throw new RuntimeException(e); }
	}
			
	public String make(Object out){
		Map<Object, Object> bnd = new HashMap<>();
		bnd.put("_", out);
		bnd.put("xPath", new XpathUtils(out));
		bnd.put("json", new JsonUtils(out));
		return template.make(bnd).toString();
	}
	
	private static String load(String file){
		try(FileInputStream in = new FileInputStream(file);
            InputStreamReader is = new InputStreamReader(in, StandardCharsets.UTF_8);
            BufferedReader br = new BufferedReader(is)) {

			StringBuilder sb =new StringBuilder();
			
			String read = br.readLine();

			while(read != null) {
			    sb.append(read).append("\n");
			    read = br.readLine();
			}
			
			return sb.toString();	
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		
	}
}
