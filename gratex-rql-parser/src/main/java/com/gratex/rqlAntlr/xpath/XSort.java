package com.gratex.rqlAntlr.xpath;

import com.gratex.rqlAntlr.xpath.convert.Convert;
import org.apache.commons.jxpath.CompiledExpression;
import org.apache.commons.jxpath.JXPathContext;

import java.text.CollationKey;
import java.text.Collator;
import java.util.*;

public class XSort extends XNode{
	
	// XNode.OBJECT_SORT
	final int mode;
	private final boolean simple; 
	
	private final List<Comparator<CmpObj>> comparables;
		
	public XSort(List<String> l){
		this(l, SORT);		
	}
	
	private Collator coll = null;
	Collator collator(){
		if(coll == null) {
			coll = supprt.getCollator();
		}
		return coll;
	}
	
	public XSort(List<String> l, int mode){
		this.mode = mode;
		comparables = new ArrayList<>(l.size());
		int cnt = 0;
		
		boolean sim = true;
		
		for(String s : l){
			if("+".equals(s)) {
				s = "+/";
			} else if("-".equals(s)) {
				s = "-/";
			}
			
			final int index = cnt;
			cnt++;
			
			int asc = 1;
			
			if(s.startsWith("+")){
				s = s.substring(1);
			}else if(s.startsWith("-")){
				asc = -1;
				s = s.substring(1);
			}
			
			final int order = asc;
			final String xp = s;
			final boolean xpSim = isSimple(xp);
			
			if(sim && !xpSim) {
				sim = false;
			} 
			
			comparables.add(new Comparator<CmpObj>() {
				final CompiledExpression p = JXPathContext.compile(xp);
				
				@Override
				public int compare(CmpObj o1, CmpObj o2) {
					Object v1 = o1.value(xpSim, index, xp, p);
					Object v2 = o2.value(xpSim, index, xp, p);
					
					if(v1 instanceof String && v2 instanceof String) {
						return order * o1.collatorKey(index).compareTo(o2.collatorKey(index));
					}
															
					if(v1 == null && v2 == null) {
						return 0;
					} 
					if(v1 == null) {
						return -1;
					}
					if(v2 == null) {
						return 1;
					}
					
					if(v1 instanceof Comparable<?>){
						Comparable c = (Comparable)v1;
						Object v = Convert.convert(v2, v1.getClass());
						if(c.getClass().equals(v.getClass())) {
							return order * c.compareTo(v);
						}
					}
					
					if(v2 instanceof Comparable<?>){
						Comparable c = (Comparable)v2;
						Object v = Convert.convert(v1, v2.getClass());
						if(c.getClass().equals(v.getClass())) {
							return  -1 * order * c.compareTo(v);
						}
					}
					
					return 0;
				}
			});
		}
		
		simple = sim;
		
	}
	
	final class CmpObj{
		final Object o;
		
		public CmpObj(Object o){
			this.o = o;
			
			cval = new Object[comparables.size()];
			bools = new boolean[comparables.size()];			
		}
		
		JXPathContext c = null;
		JXPathContext context(){
			if(c == null){
				c = JXPathContext.newContext(XContext.sharedContext, o);
				c.setLenient(true);
			}
			return c;
		}
		
		final Object[] cval;
		final boolean[] bools;
		
		Object value(boolean simple, int ind, String xp, CompiledExpression p){
			if(bools[ind]) {
				return cval[ind];
			}
			
			Object v;
			if(simple && o instanceof Map) {
				v = ((Map)o).get(xp);
			} else {
				v = p.getValue(context());
			}
								
			Object tmp = supprt.xConvert( v );			
			cval[ind] = tmp;
			bools[ind] = true;
			return tmp;
		}
		
		CollationKey ck = null;
		
		CollationKey collatorKey(int ind){
			if(ck == null) {
				ck = collator().getCollationKey((String)cval[ind]);
			}
			return ck;
		}
		
	}
	
	@Override
	public Object apply(JXPathContext inC, Object o){
		if(o instanceof List<?> ll){

            List<CmpObj> cc = new ArrayList<CmpObj>(ll.size());
			for(Object ox : ll) {
				cc.add(new CmpObj(ox));
			}
			
			Collections.sort(cc, new Comparator<CmpObj>() {
				@Override
				public int compare(CmpObj c1, CmpObj c2) {
					for(Comparator<CmpObj> c : comparables){
						int r = c.compare(c1, c2);
						if(r != 0) {
							return r;
						}
					}					
					return 0;
				}				
			});
			
			List<Object> lc = new ArrayList<Object>(ll.size());
			for(CmpObj ox : cc) {
				lc.add(ox.o);
			}
			
			return lc;
		}
		return o;
	}

	@Override
	protected int order() { return mode; }
	
	@Override
	public boolean simple() {		
		return false;
	}
}
