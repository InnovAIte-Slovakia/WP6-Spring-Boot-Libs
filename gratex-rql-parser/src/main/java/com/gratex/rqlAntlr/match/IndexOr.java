package com.gratex.rqlAntlr.match;

public class IndexOr extends IndAndOr{
	
	public IndexOr(MtNode n) {
		super("or", n);
	}

//	@Override
//	public boolean match(ITerm t) {
//		if(t instanceof AndOrModel){
//			AndOrModel m = (AndOrModel)t;
//			
//			if("or".equals(m.getType().getName())){
//				boolean mt = false; //aspon jeden musi bit
//				for(Item i : m.getItems()){
//					boolean ok = false;
//					for(MtNode ch : childs) if(ch.match(i.getNode())){
//						ok = true;
//						break;
//					}
//					if(!ok) return false;
//					else mt = true;
//				}
//				
//				return mt;	
//			}
//			
//		}
//		
//		for(MtNode m : childs) if(m.match(t)) return true;
//			
//		return false;
//	}

}
