package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.match.builder.MtBuilder;
import com.gratex.rqlAntlr.model.ITerm;

public interface MtNode {
	
	boolean match(ITerm t);

    <T> T traverse(MtBuilder<T> b);

}
