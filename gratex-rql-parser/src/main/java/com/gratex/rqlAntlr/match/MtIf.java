package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.match.builder.MtBuilder;
import com.gratex.rqlAntlr.model.ITerm;

public class MtIf implements MtNode {
	
	private final MtNode cond;
	private final MtNode then;
	
	public MtIf(MtNode cond, MtNode then) {
		this.cond = cond;
		this.then = then;
	}

	@Override
	public boolean match(ITerm t) {
    return !cond.match(t) || then.match(t);
  }

    @Override
    public <T> T traverse(MtBuilder<T> b) {
        T v = b.create(this, "implication");
        b.addProperty(v, "p", cond.traverse(b));
        b.addProperty(v, "q", then.traverse(b));
        return v;
    }

}
