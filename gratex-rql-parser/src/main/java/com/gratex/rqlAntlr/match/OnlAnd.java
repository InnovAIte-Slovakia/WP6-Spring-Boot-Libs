package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.match.builder.MtBuilder;
import com.gratex.rqlAntlr.model.ITerm;

import java.util.ArrayList;

public class OnlAnd extends AndOr{

	public OnlAnd(MtNode n) {
		super(n);
	}

	@Override
	public boolean match(ITerm t) {
		for(MtNode m : childs) {
			if(!m.match(t)) {
				return false;
			}
		}
		return true;
	}

    @Override
    public <T> T traverse(MtBuilder<T> b) {
        T v = b.create(this, "and");
        ArrayList<Object> ll = new ArrayList<>(childs.size());
        for(MtNode m : childs) ll.add( m.traverse(b) );
        b.addProperty(v, "nodes", ll);
        return v;
    }
}
