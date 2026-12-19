package com.gratex.rqlAntlr.model;

import com.gratex.rqlAntlr.model.INodeTree.Item;

public interface AndOrFilter {
	
	boolean accept(Item i);
	
}
