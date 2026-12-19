package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.RqlException;
import com.gratex.rqlAntlr.match.builder.MtBuilder;
import com.gratex.rqlAntlr.model.ITerm;

import java.util.Map;

public class MtResolver implements MtNode {
	
	private final MtNode res;
    private final String name;

	public MtResolver(String nm, Map<String, MtNode> resolve) {
        this.name = nm;
		res = resolve.get(nm);
		if(res == null) {
			throw new RqlException("Undefined custom matcher for: "+nm);
		}
	}

	@Override
	public boolean match(ITerm t) {
		return res.match(t);
	}

    @Override
    public <T> T traverse(MtBuilder<T> b) {
        T t = b.create(this, "custom");
        b.addProperty(t, "name", name);
        b.addProperty(t, "matcher", res.traverse(b));
        return t;
    }
}
