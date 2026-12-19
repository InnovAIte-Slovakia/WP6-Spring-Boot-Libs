package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.match.builder.MtBuilder;
import com.gratex.rqlAntlr.model.INodeTree.Item;
import com.gratex.rqlAntlr.model.ITerm;
import com.gratex.rqlAntlr.model.impl.AndOrModel;

import java.util.ArrayList;

public class MtAndOr extends AndOr {

	private final String op;
	public String getOp() { return op; }

	public MtAndOr(String op, MtNode n) {
		super(n);
		this.op = op;
	}

	/** @see OptAndOr#matchChioiceTail(ITerm) */
	public boolean matchChioiceHead(ITerm node) {
		for(MtNode j : childs) {
			if(j.match(node)) {
				return true;
			}
		}
		return false;
	}
	
	public boolean choice(ITerm t) {
		if(t instanceof AndOrModel m){
			boolean isOk = true;

            if(!op.equals(m.getType().getName())) {
				isOk = false;
			}
			
			if(isOk){
				for(MtNode n : childs){
			 		boolean ok = false;
					for(Item i : m.getItems()) {
						if(n.match(i.getNode())){
							ok = true;
							break;					
						}
					}
					if(!ok){
						isOk = false;
						break;
					}
				}
				
			}
			return isOk;			
		}
		return false;
	}
	
	@Override
	public boolean match(ITerm t) {
		if(t instanceof AndOrModel m){
			boolean isOk = true;

            if(!op.equals(m.getType().getName())) {
				isOk = false;
			}
			
			if(isOk){
				for(MtNode n : childs){
			 		boolean ok = false;
					for(Item i : m.getItems()) {
						if(n.match(i.getNode())){
							ok = true;
							break;					
						}
					}
					if(!ok){
						isOk = false;
						break;
					}
				}
			
				if(isOk) {
					for(Item i : m.getItems()){
						boolean ok = false;
						for(MtNode n : childs){ 
							if(n.match(i.getNode())){
								ok = true;
								break;
							}
						}
						if(!ok){
							isOk = false;
							break;
						}
					}
				}
			}
			
			return isOk;			
		}
		
//		for(MtNode n : childs) if(!n.match(t)) return false;
//		return true;
		return false;		
	}

    @Override
    public <T> T traverse(MtBuilder<T> b) {
        T v = b.create(this, "match_"+this.op);
        ArrayList<Object> ll = new ArrayList<>(childs.size());
        for(MtNode m : childs) ll.add( m.traverse(b) );
        if(!ll.isEmpty()) b.addProperty(v, "nodes", ll);
        return v;
    }
}
