package com.gratex.rqlAntlr.match;

public class MtOr extends MtAndOr {

	public MtOr(MtNode n) { super("or", n); }

//	@Override
//	public boolean match(ITerm t) {
//		if(t instanceof AndOrModel){
//			boolean isOk = true;
//			
//			AndOrModel m = (AndOrModel)t;
//			if(!"or".equals(m.getType().getName())) isOk = false;
//			
//			if(isOk){ 
//				for(MtNode n : childs){
//					boolean ok = false;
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
////		for(MtNode n : childs) if(n.match(t)) return true;
////		return false;
//		return false;				
//	}
	
	@Override
	public String toString() {
		return "{or"+childs+"}";
	}
	
}
