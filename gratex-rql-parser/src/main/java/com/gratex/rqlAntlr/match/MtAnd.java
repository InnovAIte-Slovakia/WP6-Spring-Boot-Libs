package com.gratex.rqlAntlr.match;

public class MtAnd extends MtAndOr {

	public MtAnd(MtNode n) { super("and", n); }
	
//	@Override
//	public boolean match(ITerm t) {
//		if(t instanceof AndOrModel){
//			boolean isOk = true;
//			
//			AndOrModel m = (AndOrModel)t;
//			if(!"and".equals(m.getType().getName())) isOk = false;
//			
//			if(isOk){
//				for(MtNode n : childs){
//			 		boolean ok = false;
//					for(Item i : m.getItems()) if(n.match(i.getNode())){
//						ok = true;
//						break;					
//					}
//					if(!ok){
//						isOk = false;
//						break;
//					}
//				}
//			
//				if(isOk) for(Item i : m.getItems()){
//					boolean ok = false;
//					for(MtNode n : childs){ 
//						if(n.match(i.getNode())){
//							ok = true;
//							break;
//						}
//					}
//					if(!ok){
//						isOk = false;
//						break;
//					}
//				}
//			}
//			if(isOk) return true;			
//		}
//		
////		for(MtNode n : childs) if(!n.match(t)) return false;
////		return true;
//		return false;		
//	}
	
	@Override
	public String toString() {
		return "{and"+childs+"}";
	}
}
