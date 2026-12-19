package com.gratex.rqlAntlr.match;

//import java.util.ArrayList;
//import java.util.List;
//
//import com.gratex.rqlAntlr.model.IArgument;
//import com.gratex.rqlAntlr.model.ICallOperator;
//import com.gratex.rqlAntlr.model.INodeTree;
//import com.gratex.rqlAntlr.model.ITerm;
//import com.gratex.rqlAntlr.model.INodeTree.Item;

public class OptOr extends OptAndOr{

	public OptOr(MtNode n) {
		super("or", n);
	}
	
//	@Override
//	public boolean match(ITerm t) {
//		if(requiredOne){
//			
//			return false;
//		}
//		if(childs.get(0).match(t)) return true;
//		
//		if(t instanceof INodeTree){ // and or -> AndOrModel
//			INodeTree tn = (INodeTree)t;
//			
//			if( childs.get(0) instanceof MtOr ){
//				if("or".equals(tn.getType().getName())){				
//					MtOr and = (MtOr)childs.get(0);
//					for(int j = 1; j < childs.size(); j++){
//						List<MtNode> ch = new ArrayList<MtNode>(and.getChilds());
//						ch.add(childs.get(j));
//						
//						// -------------------------------------------------------------------------------------
//						boolean isOk = true;
//						
//						for(MtNode n : ch){
//							boolean ok = false;
//							for(Item i : tn.getItems()) if(n.match(i.getNode())){
//								ok = true;
//								break;					
//							}
//							if(!ok){
//								isOk = false;
//								break;
//							}
//						}
//						
//						if(isOk) for(Item i : tn.getItems()){
//							boolean ok = false;
//							for(MtNode n : ch){ 
//								if(n.match(i.getNode())){
//									ok = true;
//									break;
//								}
//							}
//							if(!ok){
//								isOk = false;
//								break;
//							}
//						}
//						
//						if(isOk) return true;			
//						
//						// -------------------------------------------------------------------------------------					
//					}
//				}
//			}else{
//			
//				for(INodeTree.Item i : tn.getItems()) if(i.getOp() != null && i.getOp() != t.get("or")) return false;
//				
//				// prvy musi matchnut
//				MtNode n = childs.get(0);
//				boolean m = false;
//				for(INodeTree.Item i : tn.getItems()) if(n.match(i.getNode())){
//					m = true;
//					break;					
//				}
//				if(!m) return false;
//				
//				for(INodeTree.Item i : tn.getItems()){
//					boolean match = false;
//					for(MtNode j : childs){ // musi obsahovat vsetky vnorene
//						if(j.match(i.getNode())){
//							match = true;
//							break;
//						}
//					}				
//					if(match) return true;
//				}
//			}
//			
//		}else if(t instanceof ICallOperator){ // n args -> CallOperatorModel
//			ICallOperator n = (ICallOperator)t;
//			
//			if(n.getType() == t.get("or")){ // no order
//				for(IArgument a : n.getArguments()){
//					boolean match = false;
//					for(MtNode j : childs){  // musi obsahovat vsetky vnorene
//						if(j.match(a)){
//							match = true;
//							break;
//						}
//					}				
//					if(match) return true;
//				}				
//			}
//		}
//		
//		return false;
//	}

}
