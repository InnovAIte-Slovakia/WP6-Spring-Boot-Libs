package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.match.builder.MtBuilder;
import com.gratex.rqlAntlr.model.INodeTree;
import com.gratex.rqlAntlr.model.ITerm;

import java.util.ArrayList;
import java.util.List;

public class Chioice implements MtNode{

	public Chioice(OptAndOr n) {
		childs.add(n);
	}

	protected List<OptAndOr> childs = new ArrayList<>();
	public void add(OptAndOr n){ childs.add(n); }
	
	@Override
	public boolean match(ITerm t) {
		if(t instanceof INodeTree n){

            OptAndOr f = childs.get(0);
			MtAndOr fao = f.first();
			if(fao != null && !fao.choice(n)) {
				return false;
			}				
			
			for(INodeTree.Item i : n.getItems()){
				boolean mt = false;
				for(OptAndOr m : childs){
					if(fao != null && f == m){ // prvy
						if(fao.matchChioiceHead(i.getNode()) || f.matchChioiceTail(i.getNode())){
							mt = true;
							break;
						}
					}else if(m.matchChioice(i.getNode())){
						mt = true;
						break;
					}
				}
				if(!mt) {
					return false;
				}
			}
			
			for(OptAndOr m : childs){
				if(m.isRequiredOne()){		
					if(m.matchRequiredOne(t)) {
						break;
					}
					boolean mt = false;
					for(INodeTree.Item i : n.getItems()) {
						if(m.matchRequiredOne(i.getNode())){
							mt = true;
							break;					
						}
					}
					if(!mt) {
						return false;
					}
				}
				
				if(!m.isNoFirst()){			
					if(fao != null || m.matchFirst(t)) {
						break;
					}
					boolean mt = false;
					for(INodeTree.Item i : n.getItems()) {
						if(m.matchFirst(i.getNode())){
							mt = true;
							break;					
						}
					}
					if(!mt) {
						return false;
					}
				}
			}
			
			return true;
		}else{
			for(OptAndOr m : childs) {
				if(m.isRequiredOne() && !m.match(t)) {
					return false;
				}
			}
		}
		for(OptAndOr m : childs) {
			if(m.match(t)) {
				return true;
			}
		}
		return false;
	}

    @Override
    public <T> T traverse(MtBuilder<T> b) {
        T v = b.create(this, "choice");
        ArrayList<Object> ll = new ArrayList<>(childs.size());
        for(MtNode m : childs) ll.add( m.traverse(b) );
        if(!ll.isEmpty()) b.addProperty(v, "nodes", ll);
        return v;
    }
}
