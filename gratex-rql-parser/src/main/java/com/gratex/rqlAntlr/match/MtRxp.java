package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.match.builder.MtBuilder;
import com.gratex.rqlAntlr.model.IArrayValue;
import com.gratex.rqlAntlr.model.ITerm;
import com.gratex.rqlAntlr.model.ITypedValue;
import com.gratex.rqlAntlr.model.IValue;

import java.util.regex.Pattern;

public class MtRxp implements MtNode{
	enum Type{ Regexp, Eq, Like }
		
	private final Type t;
	private final String rxp;
	private final boolean mt;
	
	private String unEscape(String rxp){
		StringBuilder sb = new StringBuilder();
		boolean esc = false;
		for(int i = 1; i < rxp.length()-1; i++){
			char c = rxp.charAt(i);
			if(esc){
				sb.append(c);
				esc = false;
			}else{
				switch (c) {
					case '\\':
						esc = true;
						break;
					default:
						sb.append(c);
						break;
				}
			}
		}
		return sb.toString();
	}
	
	public MtRxp(String rxp){
		this(rxp, true);
	}
	
	public MtRxp(String rxp, boolean mt) {
		this.mt = mt;
		char tc = rxp.charAt(0);
		if(tc == '"'){
			t = Type.Like;
			this.rxp = unEscape(rxp).toLowerCase();
		}else if(tc == '\''){
			this.rxp = unEscape(rxp);
			t = Type.Eq;
		}else if(tc == '`'){
			t = Type.Regexp;
			this.rxp = unEscape(rxp);
			p = Pattern.compile(this.rxp); 
		}else{
			this.rxp = rxp;
			t = Type.Eq;			
		}
		
	}
	
	private Pattern p;
	
	public boolean match(String v) {
		if(v == null) {
			v = "";
		}
		
		if(t == Type.Regexp){
			return mt == p.matcher(v).matches();	
		}else if(t == Type.Eq){
			return mt == rxp.equals(v);
		}else if(t == Type.Like){
			return mt == v.toLowerCase().contains(rxp);
		}
		return false;
	}
	
	@Override
	public boolean match(ITerm t) {
		if(t instanceof ITypedValue tv){
            return match(tv.getValue(null));
		}else if(t instanceof IArrayValue av){
            if(rxp.isEmpty() && av.getValues().isEmpty()) {
				return true;
			}
			for(IValue v : av.getValues()){
				if( match(v) ) {
					return true;
				}
			}
		}
		return false;
	}
	
	@Override
	public String toString() {
		return "'"+rxp+"'";
	}
	
	public boolean match(int num){ return true; }

    @Override
    public <T> T traverse(MtBuilder<T> b) {
        T v = b.create(this, "regex");
        b.addProperty(v, "type", this.t.toString());
        b.addProperty(v, "value", mt);
        b.addProperty(v, "pattern", rxp);
        return v;
    }
}
