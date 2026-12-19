package com.gratex.rqlAntlr.conf;

import com.gratex.rqlAntlr.model.ITraverse;

public interface IRequestTraverse {

	ITraverse apply(ITraverse t);
	
}
