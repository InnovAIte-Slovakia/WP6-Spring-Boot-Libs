package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.match.builder.MtBuilder;
import com.gratex.rqlAntlr.model.ITerm;

public class MtIfIf implements MtNode {
	
	private final MtNode a;
	private final MtNode b;
	
	public MtIfIf(MtNode a, MtNode b) {
		this.a = a;
		this.b = b;
	}

	@Override
	public boolean match(ITerm t) {
		if(a.match(t)) {
			return b.match(t);
		}
        return !b.match(t); //|| a.match(t);
  }

    @Override
    public <T> T traverse(MtBuilder<T> b) {
        T v = b.create(this, "equivalence");
        b.addProperty(v, "p", a.traverse(b));
        b.addProperty(v, "q", this.b.traverse(b));
        return v;
    }
}
