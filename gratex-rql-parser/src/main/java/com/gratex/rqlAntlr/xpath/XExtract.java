package com.gratex.rqlAntlr.xpath;

import org.apache.commons.jxpath.CompiledExpression;
import org.apache.commons.jxpath.JXPathContext;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * sample with elemMatch
 * xExtract(/documentReferences,/assignedTo,eq(businessCode,BD-0000007375))&elemMatch(documentReferences,eq(businessCode,BD-0000007375))
 *  */
public class XExtract extends XNode{
	
	private final XNode n;
	
	public XExtract(List<String> xpath, XNode n) {
		this.lxpath = xpath;
		this.n = n;
	}
	
	private final List<String> lxpath;
	
	@Override
	public Object apply(JXPathContext inC, Object in) {
		List l = (List)in;
		List<Object> out = new ArrayList<>();		
		
		if(lxpath.size() == 1){
			
			CompiledExpression exp = JXPathContext.compile(lxpath.get(0));
			
			for(Object o : l){
				JXPathContext c = JXPathContext.newContext(XContext.sharedContext, o);
				c.setLenient(true);
				Object v = exp.getValue(c);
				if(v == null) {
					continue;
				}
				
				if(v instanceof List tmp){
                    if(n != null){
						for(Object x : tmp){
              Object y = n.apply(null, x);
							if(y != null) {
								out.add(y);
							}
						}
					}else{
						out.addAll(tmp);
					}
				}else{
					if(n != null){
						Object x = n.apply(null, v);
						if(x != null) {
							out.add(x);
						}
					}else{
						out.add(v);
					}
				}
			}			
		}else{
			List<KeyExpression> exps = new ArrayList<>(lxpath.size());
			for(String s : lxpath){
				String k = s;
				String[] pt = k.split("/");
				int i = pt.length - 1;
				while(i > 0){
					if(!pt[i].isEmpty()){
						k = pt[i];
						break;
					}
					i --;
				}				
				exps.add(new KeyExpression(k, JXPathContext.compile(s)));
			}
			
			for(Object o : l){
				JXPathContext c = JXPathContext.newContext(XContext.sharedContext, o);
				c.setLenient(true);
				Object v = exps.get(0).exp.getValue(c);
				if(v == null) {
					continue;
				}
				
				if(v instanceof List){
					
					List<Object> vals = new ArrayList<>(exps.size() - 1);
					for(int i = 1; i< exps.size(); i++) {
						vals.add( exps.get(i).exp.getValue(c) );
					}
					
					for(Object inO : (List)v){
            if(inO instanceof Map){
							Map<Object, Object> m = new LinkedHashMap((Map)inO);
							for(int i = 1; i< exps.size(); i++) {
								m.put(exps.get(i).key, vals.get(i-1));
							}
							
							if(n == null) {
								out.add(m);
							} else{
								Object y = n.apply(null, m);
								if(y != null) {
									out.add(y);
								}
							}
						}else{
							Map<Object, Object> m = new LinkedHashMap<>();
							m.put(exps.get(0).key, inO);
							for(int i = 1; i< exps.size(); i++) {
								m.put(exps.get(i).key, vals.get(i-1));
							}							
							
							if(n == null) {
								out.add(m);
							} else{
								Object y = n.apply(null, m);
								if(y != null) {
									out.add(y);
								}
							}
						}
					}
					
				}else if(v instanceof Map){
					Map<Object, Object> m = new LinkedHashMap((Map)v);
					for(int i = 1; i< exps.size(); i++){
						Object q = exps.get(i).exp.getValue(c);
						m.put(exps.get(i).key, q);
					}
					
					if(n == null) {
						out.add(m);
					} else{
						Object y = n.apply(null, m);
						if(y != null) {
							out.add(y);
						}
					}
				}else{
					Map<Object, Object> m = new LinkedHashMap<>();
					m.put(exps.get(0).key, v);
					for(int i = 1; i< exps.size(); i++){
						Object q = exps.get(i).exp.getValue(c);
						m.put(exps.get(i).key, q);
					}
					
					if(n == null) {
						out.add(m);
					} else{
						Object y = n.apply(null, m);
						if(y != null) {
							out.add(y);
						}
					}
				}
				
			}
		}	
		
		return out;
	}
	
	static class KeyExpression{
		final String key;
		final CompiledExpression exp;
		
		public KeyExpression(String key, CompiledExpression exp) {
			this.key = key;
			this.exp = exp;
		}		
	}
	
	@Override
	protected int order() {
		return XNode.GROUP;
	}

	@Override
	public boolean simple() { // TODO optimize		
		return false;
	}
	
}
