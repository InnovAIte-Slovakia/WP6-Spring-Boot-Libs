package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.match.builder.MtBuilder;
import com.gratex.rqlAntlr.model.ITerm;

public class Any implements MtNode {
	
	public Any(){}
	
	@Override
	public boolean match(ITerm t) {
		return true;
	}

    @Override
    public <T> T traverse(MtBuilder<T> b) {
        T v = b.create(this, "any");
        return v;
    }
}
