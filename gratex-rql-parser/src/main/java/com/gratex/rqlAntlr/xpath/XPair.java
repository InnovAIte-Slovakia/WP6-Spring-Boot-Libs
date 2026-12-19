package com.gratex.rqlAntlr.xpath;

import org.apache.commons.jxpath.CompiledExpression;
import org.apache.commons.jxpath.JXPathContext;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class XPair extends XNode{

	private final Object key;
	public Object getKey() { return key; }
	
	private final Object value;
	public Object getValue() { return value; }

	public XPair(Object key, Object value) {
		this.key = key;
		this.value = value;
	}

	@Override
	public Object[] apply(JXPathContext inC, Object o) {
		inC = get(inC, o);
		return new Object[]{ 
				key instanceof XNode ? ((XNode)key).apply(inC, o) : resolve(key.toString(), inC), 
				value instanceof XNode ? ((XNode)value).apply(inC, o) : resolve(value.toString(), inC) 
			};
	}
	
	public void apply(JXPathContext inC, Map<Object, Object> m, Object o){
		JXPathContext oc = get(inC, o);
		
		String k = key.toString();
		if(k.startsWith("^")){
			k = k.substring(1);
			
			String val = value.toString();
			int ind = val.lastIndexOf("/");
			String v = ind > 0 ? val.substring(0, ind) : "/" ;
			
			Object rv = resolve(v, oc);
			if(rv != null){
				if(rv instanceof Map){
					Map<Object, Object> rm = (Map)rv;
					String kv = ind == -1 ? val : val.substring(ind+1);
					for(Map.Entry<Object, Object> e : rm.entrySet()){
						String ss = e.getKey().toString();
						if(ss.startsWith(kv)){
							String sf = ss.substring(kv.length());
							if(sf.isEmpty() || sf.startsWith("_")) {
								m.put(k+sf , e.getValue());
							}
						}
					}
				}else if(rv instanceof List){
					for(Object le : (List)rv){
						if(le instanceof Map){
							Map<Object, Object> rm = (Map)le;
							String kv = ind == -1 ? val : val.substring(ind+1);
							for(Map.Entry<Object, Object> e : rm.entrySet()){
								String ss = e.getKey().toString();
								if(ss.startsWith(kv)){
									String sf = ss.substring(kv.length());
									if(sf.isEmpty() || sf.startsWith("_")) {
										m.put(k+sf , e.getValue());
									}
								}
							}	
						}
					}
				}else{
					m.put(k, rv);
				}
			}
		}else{		
			m.put( key instanceof XNode ? ((XNode)key).apply(inC, o) : resolve(k, oc) , 
			       value instanceof XNode ? ((XNode)value).apply(inC, o) : resolve(value.toString(), oc));
		}
	}
	
	Object resolve(String xp, JXPathContext oc){
		if(xp.startsWith("'")) {
			return xp.substring(1);
		}
		if(xp.startsWith("[]")){
			CompiledExpression p = JXPathContext.compile(xp.substring(2)); // .newContext(o)
			Iterator<?> i = p.iterate(oc);
			List<Object> l = new ArrayList<>();
			while(i.hasNext()) {
				l.add(i.next());
			}
			return l;
		}
		
		return oc.getValue(xp);
	}
	
	@Override
	protected int order() { return MODIFY; }

	@Override
	public boolean simple() { // TODO optimize		
		return false;
	}
		
}
