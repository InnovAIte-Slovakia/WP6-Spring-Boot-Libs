package com.gratex.rqlAntlr.model;

import com.gratex.rqlAntlr.model.INodeTree.Item;

public interface AndOrModifier {

    ITraverse accept(Item i);

}
