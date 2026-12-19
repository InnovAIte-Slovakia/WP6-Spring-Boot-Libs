package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.match.builder.MtBuilder;
import com.gratex.rqlAntlr.model.IArgument;
import com.gratex.rqlAntlr.model.ICallOperator;
import com.gratex.rqlAntlr.model.INodeTree;
import com.gratex.rqlAntlr.model.ITerm;

public class OnAll implements MtNode {
	private final MtNode n;

	public OnAll(MtNode n) {
		this.n = n;
	}

	public boolean matchRec(ITerm t) {		
		if(t instanceof INodeTree tmp){
            for(INodeTree.Item i : tmp.getItems()) {
				if(!matchRec(i.getNode())) {
					return false;
				}
			}
		}else if(t instanceof ICallOperator tmp){
            String ot = tmp.getType().getName();
			
			if("and".equals(ot) || "or".equals(ot)){
				for(IArgument a : tmp.getArguments()) {
					if(!matchRec(a) ) {
						return false;
					}
				}
			} else {
				return n.match(t);
			}	
		} else {
			return n.match(t);
		}
		
		return true;
	}
	
	@Override
	public boolean match(ITerm t) {
		return matchRec(t);
	}

    @Override
    public <T> T traverse(MtBuilder<T> b) {
        T v = b.create(this, "onAll");
        b.addProperty(v, "node", n.traverse(b));
        return v;
    }
}
