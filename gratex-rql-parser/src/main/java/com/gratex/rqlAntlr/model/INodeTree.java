package com.gratex.rqlAntlr.model;

import java.util.Deque;
import java.util.List;

public interface INodeTree extends ITraverse, IType {
	
	ITraverse replace(AndOrFilter f, ITraverse t);
	
	ITraverse replaceAll(AndOrFilter f, ITraverse t);

	ITraverse replaceAll(AndOrModifier f);

	ITraverse filter(AndOrFilter f);

    /** recursive filter */
    ITraverse filterAll(AndOrFilter f);

  /** recursive filter */
  ITraverse filterAll(AndOrFilter f, Deque<INodeTree> stack);
	
	List<Item> getItems();
	
	class Item{
		
		/** null if first. */
		private final IOpType op; 
		
		private final ITraverse node;
		
		public Item(IOpType op, ITraverse node) {
			this.op = op;
			this.node = node;
		}

		public IOpType getOp() { return op; }
		
		public ITraverse getNode() { return node; }

		@Override
		public String toString() {
			return "Item [op=" + op + ", node=" + node + "]";
		}
	}
}
