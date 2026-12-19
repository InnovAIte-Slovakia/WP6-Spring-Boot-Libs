package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.match.builder.MtBuilder;
import com.gratex.rqlAntlr.model.*;

import java.util.ArrayList;
import java.util.List;

public class MtElm implements MtNode{

	private final List<String> names = new ArrayList<>();
	public void addName(String n){ names.add(n); }
	
//	private Integer min = null;
//	public void setMin(Integer min) { this.min = min; }
//	
//	private Integer max = null;
//	public void setMax(Integer max) { this.max = max; }
	
	private final List<MtNode> sub = new ArrayList<>();
	public void add(MtNode n){ sub.add(n); }
	
	public void add(String n){ sub.add( new MtRxp(n)); }	
	public void addNot(String n){ sub.add( new MtRxp(n, false)); }
	public void add(List<String> l) { sub.add(new RexpArray(l)); }
	
	private boolean checkName(com.gratex.rqlAntlr.model.IOpType t){
    return !(t == null || names.isEmpty()) && !names.contains(t.getName());
  }
	
//	@Override
//	public boolean match(int num){
//		if(min == null) return num > 0;
//		if(min < num) return false;
//		if(max != null) return max >= num;
//		return num == min; 
//	}
	
	private boolean rec = false;
	public void recursive(){ rec = true; }
	
	private boolean one = false;
	public void one(){ one = true; }
	
	public boolean matchRec(ITerm t) {
		if(matchTerm(t)) {
			return true;
		}
		if(t instanceof INodeTree tmp){
            for(INodeTree.Item i : tmp.getItems()) {
				if( matchRec(i.getNode()) ) {
					return true;
				}
			}
		}else if(t instanceof ICallOperator tmp){
            for(IArgument a : tmp.getArguments()) {
				if( matchRec(a) ) {
					return true;
				}
			}
		}else if(t instanceof IComparison tmp){
            return matchRec(tmp.getValue());
		}
		return false;
	}

  public void matchRec(ITerm t, IntRef r) {
    if(matchTerm(t)) {
		r.i ++;
	} else {
      if (t instanceof INodeTree tmp) {
          for (INodeTree.Item i : tmp.getItems()) {
			matchRec(i.getNode(), r);
		}
      } else if (t instanceof ICallOperator tmp) {
          for (IArgument a : tmp.getArguments()) {
			matchRec(a, r);
		}
      } else if (t instanceof IComparison tmp) {
          matchRec(tmp.getValue(), r);
      }
    }
  }

  static class IntRef{
    int i = 0;
  }

	@Override
	public boolean match(ITerm t) {
		if(rec){
      if(min == null && max == null) {
		return matchRec(t);
	}
      IntRef r = new IntRef();
      matchRec(t, r);
      return (min == null || r.i >= min) && (max == null || r.i <= max);
    }
		return matchTerm(t);
	}
	
	public boolean matchTerm(ITerm t) {
		if(t instanceof INodeTree n){ // and or -> AndOrModel
			if(names.isEmpty())
			 {
				return false; // ziadny and/or
			}

            for(INodeTree.Item i : n.getItems()) {
				if(checkName(i.getOp())) {
					return false;
				}
			}

			for(MtNode j : sub){ // musi obsahovat vsetky vnorene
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
			
			return true;
			
		}else if(t instanceof ICallOperator n){ // n args -> CallOperatorModel
            if(checkName(n.getType())) {
				return false;
			}
			
			if(n.getType() == t.get("and") || n.getType() == t.get("or")){ // no order
				if(names.isEmpty())
				 {
					return false; // ziadny and/or
				}
				
				for(MtNode j : sub){  // musi obsahovat vsetky vnorene
					boolean match = false;
					for(IArgument a : n.getArguments()) {
						if(j.match(a)){
							match = true;
							break;					
						}
					}
					if(!match) {
						return false;
					}
				}
				
				return true;
			}else{ // order
				if(sub.isEmpty() && !n.getArguments().isEmpty()) {
					return false;
				}
				
				for(int i = 0; i < sub.size(); i++){
					MtNode mt = sub.get(i);					
					if(i < n.getArguments().size()){
						IArgument a = n.getArguments().get(i);
						if(!mt.match(a)) {
							return false;
						}
					}else if(!(mt instanceof Any)) {
						return false;
					}
				}
				
				for(int i = 0; i < n.getArguments().size(); i++){
					IArgument a = n.getArguments().get(i);
					if(i < sub.size()){
						MtNode q = sub.get(i);
						if(!q.match(a)) {
							return false;
						}
					}else{
						MtNode q = sub.get(sub.size()-1);
						if(one){
							if(! q.match(a)) {
								return false;
							}
						}else if(!(q instanceof Any)) {
							return false;
						}						
					}
				}
				return true;
			}			
		}else if(t instanceof IComparison n){ // 2 args -> Comparison
            if(checkName(n.getType())) {
				return false;
			}
			if(sub.size() == 2){
				MtNode q = sub.get(0);
				if(q instanceof MtRxp r){
                    if(!r.match(n.getName()))
					 {
						return false;
//				}else if(q instanceof CustomValue){ 
//					if(!((CustomValue)q).match(n.getName())) return false;
					}
				}else if(!(q instanceof Any)) {
					return false;
				}
				
				return sub.get(1).match(n.getValue());
			}else if(sub.size() == 1){
				MtNode q = sub.get(0);
//				if(q instanceof Any) return true;
				return q.match(n.getValue());				
			}
			return false;
		}
		return false;
	}

  Integer max = null;
  Integer min = null;

  public void setMax(Integer max) {
    this.max = max;
  }

  public void setMin(Integer min) {
    this.min = min;
  }

  //	@Override
//	public String toString() {
//		return "{"+names+sub+"("+(min == null ? "" : min)+"-"+(max == null ? "" : max)+")}";
//	}

    @Override
    public <T> T traverse(MtBuilder<T> b) {
        T v = b.create(this, "element");
        if(min != null) b.addProperty(v, "min", min);
        if(max != null) b.addProperty(v, "max", max);
        b.addProperty(v, "names", names);
        b.addProperty(v, "recursive", rec);

        ArrayList<Object> ll = new ArrayList<>(sub.size());
        for(MtNode m : sub) ll.add( m.traverse(b) );
        if(!ll.isEmpty()) b.addProperty(v, "arguments", ll);

        return v;
    }
}
