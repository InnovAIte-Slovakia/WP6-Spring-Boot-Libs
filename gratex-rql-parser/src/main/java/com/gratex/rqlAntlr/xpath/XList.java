package com.gratex.rqlAntlr.xpath;

import org.apache.commons.jxpath.JXPathContext;

import java.util.ArrayList;
import java.util.List;

public class XList extends XNode{
	
	private final List<ModeXNode> values;
	
	public XList(List<Object> values) {
		this.values = new ArrayList<>(values.size());
		for(Object o : values) {
			if(o instanceof XNode){
				this.values.add(new ModeXNode((XNode)o));
			}else{
				String tmp = o.toString();
				if(tmp.startsWith("+")) {
					this.values.add(new ModeXNode(true, new XSelect(tmp.substring(1))));
				} else {
					this.values.add(new ModeXNode(new XSelect(tmp)));
				}
			}
		}
	}

	@Override
	public Object apply(JXPathContext inC, Object o) {
		inC = get(inC, o);
		List<Object> l = new ArrayList<>();
		for(ModeXNode n : values){
			if(n.iterable){
				Object r = n.node.apply(inC, o);
				if(r instanceof Iterable){
					for(Object tmp : (Iterable<?>)r) {
						l.add(tmp);
					}
				} else {
					l.add(r);
				}
			} else {
				l.add(n.node.apply(inC, o));
			}
		}
		return l;
	}
	
	@Override
	protected int order() { return MODIFY; }
	
	static class ModeXNode{
		final boolean iterable;
		final XNode node;
		
		ModeXNode(XNode node) {
			this(false, node);
		}
		
		ModeXNode(boolean iterable, XNode node) {
			this.iterable = iterable;
			this.node = node;
		}		
	}
	
	@Override
	public boolean simple() { // TODO optimize		
		return false;
	}
}
