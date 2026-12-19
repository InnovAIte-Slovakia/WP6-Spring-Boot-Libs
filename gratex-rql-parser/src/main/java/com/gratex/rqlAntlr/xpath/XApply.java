package com.gratex.rqlAntlr.xpath;

import com.gratex.rqlAntlr.RqlException;

import java.util.Collections;
import java.util.List;

public class XApply{

	private final List<XNode> values;
	private final boolean one;
	private final boolean first;
	
	public boolean isOne() { return one; }
	public boolean isFirst() { return first; }

	public XApply(List<XNode> values, boolean first, boolean one) {
		this.values = values;
		this.first = first;
		this.one = one;
		Collections.sort(this.values);
	}

	public void add(XNode n){
		values.add(n);
		Collections.sort(this.values);
	}
	
	public Object apply(Object o) {
		if(o == null) {
			return null;
		}
		for(XNode n : values) {
			if(n.order() != XNode.OBJECT_SORT && n.order() != XNode.SORT && n.order() != XNode.GROUP  && n.order() != XNode.EXTRACT ){
				o = n.apply(null, o);
				if(o == null) {
					return null;
				}
			}
		}
		if(first && o instanceof List l){
            if(one && l.size() != 1) {
				throw new RqlException("The query's result set has more or less than one record in it").errorCode("resultError");
			}
			if(l.isEmpty()) {
				return null;
			}
			return l.get(0);
		}
		return o;
	}

	public List preApplyAll(List l) {
		for(XNode n : values) {
			if(n.order() == XNode.OBJECT_SORT) {
				l = (List)n.apply(null, l);
			}
		}
		return l;
	}
	
	public List applyAll(List l) {
		for(XNode n : values) {
			if(n.order() == XNode.EXTRACT) {
				l = (List)n.apply(null, l);
			}
		}
		for(XNode n : values) {
			if(n.order() == XNode.GROUP) {
				l = (List)n.apply(null, l);
			}
		}
		for(XNode n : values) {
			if(n.order() == XNode.SORT) {
				l = (List)n.apply(null, l);
			}
		}
		return l;
	}
	
	public XSelect asSelect(){
		if(values.size() > 1) {
			return null;
		}
		XNode n = values.get(0);
		if(n instanceof XSelect) {
			return (XSelect)n;
		}
		return null;
	}
	
}
