package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.match.builder.MtBuilder;
import com.gratex.rqlAntlr.model.ITerm;

public class Not implements MtNode {

	private final MtNode nod;
	
	public Not(MtNode nod) {
		this.nod = nod;
	}

	@Override
	public boolean match(ITerm t) {
		return !nod.match(t);
	}

    @Override
    public <T> T traverse(MtBuilder<T> b) {
        T v = b.create(this, "not");
        b.addProperty(v, "node", nod.traverse(b));
        return v;
    }
}
