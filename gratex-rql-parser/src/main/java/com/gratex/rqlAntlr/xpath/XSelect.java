package com.gratex.rqlAntlr.xpath;

import com.gratex.bl.database.CreateEmpty;
import org.apache.commons.jxpath.CompiledExpression;
import org.apache.commons.jxpath.JXPathContext;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class XSelect extends XNode{

	private final static Pattern spl = Pattern.compile("/");
	private final static Pattern nm = Pattern.compile("^[a-zA-Z0-9_]+");
	
	private final List<String> lxpath;
	
	public List<String> getXpath() {
		if(lxpath.size() == 1) {
			return getXpath(lxpath.get(0));
		}
		return Collections.emptyList(); 
	}

	public static List<String> getXpath(String xpath) {
		List<String> l = new ArrayList<>();
		String[] p = spl.split(xpath);
		for(String s : p){
			if(s.isEmpty()) {
				continue;
			}
			Matcher m = nm.matcher(s); 
			if(m.find()){
				l.add(m.group());	
			}			
		}
		return l; 
	}
	
	public XSelect(String xpath) {
		this( Collections.singletonList(xpath) );
	}
	
	public XSelect(List<String> xpath) {
		this.lxpath = new ArrayList<>(xpath.size());
		for(String s : xpath){
			String a = s.replace(".", "/").replaceAll("\\/\\@[a-zA-Z0-9_]+\\/", "/");
			lxpath.add(a);
		}
	}
	
	boolean nodeMode = true;

	public XSelect nodeMode(){
		nodeMode = true;
		return this;
	}

	public XSelect singleMode(){
		nodeMode = false;
		return this;
	}

	class Node{
		private final String name;
		public Node(String name) { this.name = name; }
		
		private final List<Node> childs = new ArrayList<>();
		//public boolean isLeaf(){ return childs.isEmpty(); }
		
		public void add(List<String> path){
			if(path.isEmpty()) {
				return;
			}
			boolean has = false;
			for(Node n : childs) {
				if(n.name.equals(path.get(0))){
					n.add(path.subList(1, path.size()));
					has = true;
					break;
				}
			}
			if(!has){
				Node n = new Node(path.get(0));
				childs.add(n);
				n.add(path.subList(1, path.size()));
			}
		}
		
		public Object filter(Object o){
			if(childs.isEmpty()) {
				return o;
			}
			if(o instanceof Map m){
                Map om = m instanceof CreateEmpty ? (Map) ((CreateEmpty)m).createEmpty() : new LinkedHashMap<>();
				for(Node n : childs){
					Object v = n.filter(m.get(n.name));
					if(v != null) {
						om.put(n.name, v);
					}
				}
				return om;
			}else if(o instanceof List l){
                List ol = l instanceof CreateEmpty ? (List) ((CreateEmpty)l).createEmpty() : new ArrayList<>(l.size());
				for(Object e : l){
					Object v = filter(e);
					if(v != null) {
						ol.add(v);
					}
				}
				return ol;
			}
			return o;
		}
	}
	
	private Node root = null;
	
	@Override
	public Object apply(JXPathContext inC, Object o) {
		if(!nodeMode && lxpath.size() == 1){
			String xpath = lxpath.get(0);
			if(xpath.startsWith("[]")){
				CompiledExpression p = JXPathContext.compile(xpath.substring(2)); // .newContext(o)
				Iterator<?> i = p.iterate(get(inC, o));
				List<Object> l = new ArrayList<>();
				while(i.hasNext()) {
					l.add(i.next());
				}
				return l;
			}			
			return get(inC, o).getValue(xpath);
		}else{
			if(root == null){
				root = new Node(null);
				for(String xp : lxpath) {
					root.add(getXpath(xp));
				}					
			}			
			return root.filter(o);
		}
	}

	@Override
	protected int order() { return MODIFY; }
	
	@Override
	public boolean simple() { // TODO optimize		
		return false;
	}
}
