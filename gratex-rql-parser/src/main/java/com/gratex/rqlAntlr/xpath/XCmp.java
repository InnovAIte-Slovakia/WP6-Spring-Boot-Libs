package com.gratex.rqlAntlr.xpath;

import org.apache.commons.jxpath.CompiledExpression;
import org.apache.commons.jxpath.JXPathContext;

import java.util.Collections;
import java.util.Iterator;
import java.util.Map;

public abstract class XCmp extends XNode{

	private final String xPath;
	private final boolean simple;
	private final boolean itr;
	
	private final Object value;
	
	public XCmp(String xPath, Object value) {
		this.xPath = xPath;
		itr = xPath.startsWith("[]");
		simple = isSimple(itr ? xPath.substring(2) : xPath);

		this.value = value;
	}
	
	private CompiledExpression p = null;
	private String sp = null;

	/** 
	 * @param a zadal user
	 * @param b z objektu 
	 */
	protected abstract boolean compare(Object a, Object b);
	
	protected boolean cmp(Object v){
		Object val = value;
		
		if(v == null){
			if(val instanceof XBuilder.TypedValue tmp){

                if(tmp.getType() == null) {
					val = tmp.getString();
				} else {
					val = tmp.get();
				}
			}

      return val == null || ((val instanceof String) && ((String) val).isEmpty());
    }
		
		if(val instanceof XBuilder.TypedValue tmp){

            if(v instanceof String && tmp.getType() == null) {
				val = tmp.getString();
			} else {
				val = tmp.get();
			}
		}
		
		return compare(val, v);
	}
	
	@Override
	public Object apply(JXPathContext inC, Object o) {
		if(itr){

			Iterator<?> i;

			if(simple && o instanceof Map) {
				if(sp == null) sp = xPath.substring(2);
				Object v = ((Map) o).get(sp);
				if(v instanceof Iterable<?>){
					i = ((Iterable)v).iterator();
				}else if(v != null){
					i = Collections.singletonList(v).iterator();
				}else{
					i = Collections.emptyIterator();
				}
			}else {

				if (p == null) {
					if (itr) {
						p = JXPathContext.compile(xPath.substring(2));
					} else {
						p = JXPathContext.compile(xPath); // .newContext(o)
					}
				}

				i = p.iterate(get(inC, o));
			}

			while(i.hasNext()){
				Object v = xConvert( i.next() );
				
				if(cmp(v))
				 {
					return o;
//				return null;
				}
				
//				if(v == null){
//					if(value == null || ( (value instanceof String) && ( (String)value).isEmpty() ) ) return o;
//					return null;
//				}
//				
//				if(compare(value, v)) return o;
			}
			
			return null;
		}else{			
			Object v;
			
			if(simple && o instanceof Map){
				v = ((Map)o).get(xPath);
			}else{			
				if(p == null){
					if(itr){
						p = JXPathContext.compile(xPath.substring(2));
					}else{
						p = JXPathContext.compile(xPath); // .newContext(o)
					}
				}
				
				JXPathContext c = get(inC, o);
				v = p.getValue(c);
			}
			v = xConvert(v);
			
			if(cmp(v)) {
				return o;
			}
			return null;
			
//			if(v == null){
//				if(value == null || ( (value instanceof String) && ( (String)value).isEmpty() ) ) return o;
//				return null;
//			}
//			
//			if(compare(value, v)) return o;
//			
//			return null;
		}		
	}

	@Override
	protected int order() { return TRANSFORM; }
	
	@Override
	public boolean simple() { return simple; }

}
