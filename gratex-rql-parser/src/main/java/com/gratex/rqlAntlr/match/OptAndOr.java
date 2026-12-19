package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.match.builder.MtBuilder;
import com.gratex.rqlAntlr.model.IArgument;
import com.gratex.rqlAntlr.model.ICallOperator;
import com.gratex.rqlAntlr.model.INodeTree;
import com.gratex.rqlAntlr.model.ITerm;

import java.util.ArrayList;

public abstract class OptAndOr extends AndOr{

	protected final String type; 
	protected final boolean noFirst;	
	public boolean isNoFirst() { return noFirst; }

	public OptAndOr(String type, MtNode n) {
		super(n);		
		this.type = type;
		noFirst = n == null;
	}
	
	protected boolean requiredOne = false;
	public boolean isRequiredOne() { return requiredOne; }

	public void requiredOne(){ 
		requiredOne = true; 
	}
	
	protected boolean matchNodeTree(MtAndOr first, INodeTree n){
		if(!this.type.equals(n.getType().getName())) {
			return false;
		}
		
		// vsetky s prveho tam musia bit
		for(MtNode j : first.childs){
			boolean match = false;
			for(INodeTree.Item i : n.getItems()) {
				if(j.match(i.getNode())){
					match = true;
					break;				
				}
			}				
			if(!match) {
				return false;
			}
		}		
		
		// kazdy nod musi nieco matchnut >>
		for(INodeTree.Item i : n.getItems()){
			boolean match = false;
			
			for(MtNode j : first.childs) {
				if(j.match(i.getNode())){
					match = true;
					break;				
				}
			}
			
			if(!match) {
				for(int k = 1; k < childs.size(); k++){
					MtNode j = childs.get(k);
					if(j.match(i.getNode())){
						match = true;
						break;				
					}
				}
			}
			if(!match) {
				return false;
			}
		}
		
		return true;
	}
	
	protected boolean matchCallOperator(MtAndOr first, ICallOperator n){
		if(!this.type.equals(n.getType().getName())) {
			return false;
		}
		
		// vsetky s prveho tam musia bit
		for(MtNode j : first.childs){
			boolean match = false;
			for(IArgument i : n.getArguments()) {
				if(j.match(i)){
					match = true;
					break;				
				}
			}				
			if(!match) {
				return false;
			}
		}		

		// kazdy nod musi nieco matchnut >>
		for(IArgument i : n.getArguments()){
			boolean match = false;
			
			for(MtNode j : first.childs) {
				if(j.match(i)){
					match = true;
					break;				
				}
			}
			
			if(!match) {
				for(int k = 1; k < childs.size(); k++){
					MtNode j = childs.get(k);
					if(j.match(i)){
						match = true;
						break;				
					}
				}
			}
			if(!match) {
				return false;
			}
		}
		
		return true;
	}
	
	protected boolean matchNodeTree(INodeTree n, MtNode first){
		if(!this.type.equals(n.getType().getName())) {
			return false;
		}
		
		// prvy musi matchnut >>
		boolean m = false;
		for(INodeTree.Item i : n.getItems()) {
			if(first.match(i.getNode())){
				m = true;
				break;					
			}
		}
		if(!m) {
			return false;
		}
		
		// kazdy nod musi nieco matchnut >>
		for(INodeTree.Item i : n.getItems()){
			boolean match = false;
			for(MtNode j : childs) {
				if(j.match(i.getNode())){
					match = true;
					break;				
				}
			}				
			if(!match) {
				return false;
			}
		}
		return true;
	}
	
	protected boolean matchCallOperator(ICallOperator n, MtNode first){
		if(!this.type.equals(n.getType().getName())) {
			return false;
		}
		
		// prvy musi matchnut >>
		boolean m = false;
		for(IArgument i : n.getArguments()) {
			if(first.match(i)){
				m = true;
				break;					
			}
		}
		if(!m) {
			return false;
		}		
		
		// kazdy nod musi nieco matchnut >>
		
		for(IArgument i : n.getArguments()){
			boolean match = false;
			for(MtNode j : childs) {
				if(j.match(i)){
					match = true;
					break;				
				}
			}				
			if(!match) {
				return false;
			}
		}
		return true;				
	}
	
	protected boolean matchNodeTree(INodeTree n) {
		if(!this.type.equals(n.getType().getName())) {
			return false;
		}
		
		// kazdy nod musi nieco matchnut >>
		for(INodeTree.Item i : n.getItems()){
			boolean match = false;
			for(MtNode j : childs) {
				if(j.match(i.getNode())){
					match = true;
					break;		
				}
			}				
			if(!match) {
				return false;
			}
		}
		return true;
	}
	
	private boolean matchCallOperator(ICallOperator n) {
		if(!this.type.equals(n.getType().getName()))
		 {
			return false; // check type 
		}
		
		// kazdy nod musi nieco matchnut >>
		for(IArgument i : n.getArguments()){
			boolean match = false;
			for(MtNode j : childs) {
				if(j.match(i)){
					match = true;
					break;				
				}
			}				
			if(!match) {
				return false;
			}
		}
		return true;
	}
	
	public boolean matchChioice(ITerm node) {
		for(MtNode j : childs) {
			if(j.match(node)) {
				return true;
			}
		}
		return false;
	}
	
	/** @see MtAndOr#matchChioiceHead(ITerm) */
	public boolean matchChioiceTail(ITerm node) {
		for(int i = 1; i < childs.size(); i++){
			MtNode j = childs.get(i);
			if(j.match(node)) {
				return true;
			}
		}
		return false;
	}
	
	public boolean matchRequiredOne(ITerm node) {
		if(noFirst) {
			return matchChioice(node);
		} else{
			for(int j = 1; j < childs.size(); j++){
				MtNode k = childs.get(j);
				if(k.match(node)) {
					return true;
				}
			}
		}
		return false;
	}
	
	public MtAndOr first() {
		if(noFirst) {
			return null;
		}
		MtNode n = childs.get(0);
		if(n instanceof MtAndOr) {
			return (MtAndOr)n;
		}
		return null;
	}
	
	public boolean matchFirst(ITerm node) {
		MtNode first = childs.get(0);
		return first.match(node);
	}
	
	@Override
	public boolean match(ITerm t) { 
		if(noFirst){
			if(t == null) {
				return !requiredOne;
			}
			
			for(MtNode j : childs) {
				if(j.match(t)) {
					return true;
				}
			}
			
			if(t instanceof INodeTree){
				return matchNodeTree((INodeTree) t);
			}else if(t instanceof ICallOperator){
				return matchCallOperator((ICallOperator) t);
			}			
		}else{
		
			MtNode first = childs.get(0);
			
			if(requiredOne){ // aspon jeden s option musi nieco matchnut
				boolean ok = false;
				
				if(t instanceof INodeTree n){
                    for(int k = 1; k < childs.size(); k++){
						MtNode j = childs.get(k);
						for(INodeTree.Item i : n.getItems()) {
							if(j.match(i.getNode())){
								ok = true;
								break;
							}
						}
						if(ok) {
							break;
						}
					}				
				}else if(t instanceof ICallOperator n){
                    for(int k = 1; k < childs.size(); k++){
						MtNode j = childs.get(k);
						for(IArgument i : n.getArguments()) {
							if(j.match(i)){
								ok = true;
								break;
							}
						}
						if(ok) {
							break;
						}
					}
				}
				
				if(!ok) {
					return false;
				}
			}else{
				// ak to prvy matchne cele options netreba
				if(first.match(t)) {
					return true;
				}
			}
			
			if(first instanceof MtAndOr mao){
                if(!type.equals(mao.getOp())) {
					return false;
				}
				
				if(t instanceof INodeTree){
					return matchNodeTree(mao, (INodeTree) t);
				}else if(t instanceof ICallOperator){
					return matchCallOperator(mao, (ICallOperator) t);
				}
				
			}else{				
				if(t instanceof INodeTree){
					return matchNodeTree((INodeTree) t, first);
				}else if(t instanceof ICallOperator){
					return matchCallOperator((ICallOperator) t, first);
				}
				
			}
		}
		
		return false;
	}

    @Override
    public <T> T traverse(MtBuilder<T> b) {
        T v = b.create(this, "option_"+type);
        ArrayList<Object> ll = new ArrayList<>(childs.size());
        for (MtNode m : childs) ll.add(m.traverse(b));
        if(!ll.isEmpty()) b.addProperty(v, "nodes", ll);
        b.addProperty(v, "requiredOne", requiredOne);
        b.addProperty(v, "first", !noFirst);
        return v;
    }
}
