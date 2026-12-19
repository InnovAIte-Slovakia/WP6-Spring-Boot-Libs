package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.match.builder.MtBuilder;
import com.gratex.rqlAntlr.model.IArrayValue;
import com.gratex.rqlAntlr.model.ITerm;
import com.gratex.rqlAntlr.model.ITypedValue;
import com.gratex.rqlAntlr.model.IValue;

import java.util.ArrayList;
import java.util.List;

public class RexpArray implements MtNode{

	private final List<MtRxp> l;

	public RexpArray(List<String> i) {
		l = new ArrayList<>(i.size());
		for(String s : i) {
			l.add(new MtRxp(s));
		}
	}

	@Override
	public boolean match(ITerm t) {
		if(t instanceof IArrayValue v){
            for(IValue va : v.getValues()){
				if(va instanceof ITypedValue tv){
                    String sv = tv.getValue(null);
					boolean mt = false;
					for(MtRxp r : l) {
						if(r.match(sv)){
							mt = true;
							break;
						}
					}
					if(!mt) {
						return false;
					}
				} else {
					return false;
				}
			}
			return true;
		}
		return false;
	}

    @Override
    public <T> T traverse(MtBuilder<T> b) {
        T v = b.create(this, "array");
        ArrayList<Object> ll = new ArrayList<>(l.size());
        for(MtNode m : l) ll.add( m.traverse(b) );
        b.addProperty(v, "values", ll);
        return v;
    }
}
