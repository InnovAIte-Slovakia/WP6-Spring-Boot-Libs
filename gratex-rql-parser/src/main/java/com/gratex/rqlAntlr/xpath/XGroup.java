package com.gratex.rqlAntlr.xpath;

import com.gratex.rqlAntlr.xpath.agregation.ArgFunc;
import org.apache.commons.jxpath.CompiledExpression;
import org.apache.commons.jxpath.JXPathContext;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class XGroup extends XNode{
	
	private final XNode n;
	private final List<ArgFunc> af;
	
	public XGroup(List<String> xpath, XNode n, List<ArgFunc> af) {
		this.lxpath = xpath;
		this.n =  n;
		this.af = af;
	}
	
	private final List<String> lxpath;
	
	@Override
	public Object apply(JXPathContext inC, Object in) {
		List l = (List)in;
		
		List<CompiledExpression> xpaths = new ArrayList<>(lxpath.size());
		for(String p : lxpath) {
			xpaths.add(JXPathContext.compile(p));
		}
		
		if(af == null || af.isEmpty()){
		
			Map<List<Object>, Object> out = new LinkedHashMap();		
			for(Object o : l){
				JXPathContext c = JXPathContext.newContext(XContext.sharedContext, o);
				c.setLenient(true);
				List<Object> s = new ArrayList<>(lxpath.size());
				for(CompiledExpression p : xpaths){
					Object v = p.getValue(c);
					s.add(v);
				}
				if(!out.containsKey(s)) {
					out.put(s, o);
				}
			}
			
			if(n == null) {
				return new ArrayList(out.values());
			}
			
			List r = new ArrayList(out.size());
			for(Object o : out.values()){
				Object q = n.apply(null, o);
				if(q != null) {
					r.add(q);
				}
			}
			
			return r;
			
		}else{
			Map<List<Object>, List<BigDecimal>> out = new LinkedHashMap();
			
			for(Object o : l){
				JXPathContext c = JXPathContext.newContext(XContext.sharedContext, o);
				c.setLenient(true);
				if(n != null && n.apply(null, o) == null) {
					continue;
				}
				
				List<Object> s = new ArrayList<>(lxpath.size());
				for(CompiledExpression p : xpaths){
					Object v = p.getValue(c);
					s.add(v);
				}
				
				List<BigDecimal> ld = out.get(s);
				if(ld == null){
					ld = new ArrayList<BigDecimal>(af.size());
					for(int i = 0; i < af.size(); i++) {
						ld.add(null);
					}
					out.put(s, ld);
				}
				
				for(int i = 0; i < af.size(); i++){
					BigDecimal v = ld.get(i);
					v = af.get(i).apply(v, c);
					ld.set(i, v);
				}
				
			}
			
			List r = new ArrayList(out.size());
			for(Map.Entry<List<Object>, List<BigDecimal>> e : out.entrySet()){
				Map<String, Object> rm = new LinkedHashMap<>();
				r.add(rm);
				for(int i = 0; i < lxpath.size(); i++){
					StringBuilder sb = new StringBuilder();
					for(String nm : XSelect.getXpath(lxpath.get(i))){
						if(sb.length() > 0) {
							sb.append("_");
						}
						sb.append(nm);
					}					
					rm.put(sb.toString(), e.getKey().get(i));
				}
				for(int i = 0; i < af.size(); i++) {
					rm.put(af.get(i).toName(), e.getValue().get(i));
				}				
			}
			
			return r;
			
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
