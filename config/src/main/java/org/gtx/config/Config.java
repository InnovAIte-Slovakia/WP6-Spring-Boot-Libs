package org.gtx.config;

import org.antlr.v4.runtime.*;
import org.gtx.config.impl.ConfigLexer;
import org.gtx.config.impl.ConfigParser;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

public class Config extends Node{

    /** close in */
    public static Config load(InputStream in){
        if(in == null) throw new IllegalArgumentException("in == null");
        
        final StringBuilder sb = new StringBuilder();
        
        try {
            ConfigLexer cl = new ConfigLexer(CharStreams.fromStream(in));
            ConfigParser cp = new ConfigParser( new CommonTokenStream(cl));
            cp.addErrorListener(new BaseErrorListener() {
				@Override
				public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol, int line, int charPositionInLine, String msg, RecognitionException e) {
					sb.append(line+":"+charPositionInLine+" : "+msg);
				}				
			});
          //cp.setErrorHandler( new BailErrorStrategy() );
            cp.setErrorHandler(new DefaultErrorStrategy());                        
            Config c = cp.config().c;
            if(sb.length() > 0) throw new RuntimeException(sb.toString());
            return c;
        } catch (Exception e) {
            throw new RuntimeException(sb.toString(), e);
        }finally {
            try { in.close();
            } catch (IOException e) { throw new RuntimeException(e); }
        }        
    }

    private String name;
    
	public void setName(String name) {
			this.name = name;
		}

	public String getName() {
			return name;
		}

	public Config() {
		super(null);
	}

	@Override
	public String toString() {
		return "/";
	}
	
	private Object resolve(Object a, Object b){
		if(a instanceof List<?> l1 && b instanceof List<?> l2){
            List<Object> nl = new ArrayList<>(l1.size() + l2.size());
			nl.addAll(l2);
			nl.addAll(l1);
			return nl;
		}else if(a instanceof Map<?, ?> m2 && b instanceof Map<?, ?> m1){
            Map<Object, Object> nm = new LinkedHashMap<>(m2);
			for(Map.Entry<?, ?> e : m1.entrySet()){
				Object v = m2.get(e.getKey());
				if(v == null) nm.put(e.getKey(), e.getValue());
				else nm.put(e.getKey(), resolve(v, e.getValue()));
			}
			return nm;
		}else{
			if(b != null) return b;
			return a;
		}
	}
	
	private void add(Node c, Node a, String pref, List m){
		Object v =  resolve(c.value(), a.value());
		if(v != null) c.value(v);

		for(Node s : a.childs()) if(!pref.isEmpty() || !"import".equals(s.name())){
			Node act = c.child(s.name());
			if(act == null) act = c.create(s.name());
			String fn = pref.isEmpty() ? s.name() : pref+"."+s.name();
			if(m != null && m.contains(fn)) continue;
			add(act, s, fn,m);
		}
	}

	private HashMap<String, HashMap<String, Object>> functions = null;

	public void add(String func, String arg, Object o) {
		if(functions == null) functions = new HashMap<>();
		HashMap<String, Object> f = functions.get(func);
		if(f == null){
			f = new HashMap<>();
			functions.put(func, f);
		}
		f.put(arg, o);
	}

	public HashMap<String, Object> function(String nm){
		if(functions == null) return null;
		return functions.get(nm);
	}

	private void addFunctions(Config c){
		if(c.functions == null) return;
		if(this.functions == null) this.functions = new HashMap<>(c.functions);
		else this.functions.putAll(c.functions);
	}

	private List exclude(Object l){
	    if(l == null) return null;
	    if (l instanceof List) return (List)l;
	    return Collections.singletonList(l);
    }

	public Config resolve(Lookup l){
		Object o = this.get("import");
		if(o == null) return this;
		
		Config r = new Config();

		if(o instanceof List<?> c){
            for(Object t : c){
			    if(t instanceof Map m){
                    Config cx = l.load(m.get("import").toString()).resolve(l);
                    add(r, cx, "", exclude(m.get("exclude")));
					r.addFunctions(cx);
                }else{
					Config cx = l.load(t.toString()).resolve(l);
			    	add(r, cx,"", null);
					r.addFunctions(cx);
				}
            }
		}else{
            if(o instanceof Map m) {
                Config cx = l.load(m.get("import").toString()).resolve(l);
                add(r, cx, "", exclude(m.get("exclude")));
				r.addFunctions(cx);
            }else{
            	Config cx = l.load(o.toString()).resolve(l);
            	add(r, cx, "", null);
				r.addFunctions(cx);
			}
        }
		
		add(r, this, "", null);
		r.addFunctions(this);

		return r;
	}

}
