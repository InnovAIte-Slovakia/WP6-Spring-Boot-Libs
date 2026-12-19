package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.match.builder.MtBuilder;
import com.gratex.rqlAntlr.model.AndOrFilter;
import com.gratex.rqlAntlr.model.INodeTree;
import com.gratex.rqlAntlr.model.ITerm;
import com.gratex.rqlAntlr.model.ITraverse;

import java.util.ArrayList;
import java.util.List;

public class GlobalParam {
  private final List<MtNode> options = new ArrayList<>();
  public void add(MtNode n){ options.add(n); }

  private int min = -1;
  private int max = -1;

  public GlobalParam max(int m){
    this.max = m;
    return this;
  }

  public GlobalParam min(int m){
    this.min = m;
    return this;
  }

  public boolean checkNone(){
    if(min == -1 && max == -1) {
		return true;
	}
    if(max == -1) {
		return 0 == min;
	}
    return min == 0;
  }

  private String checkRoot = null;
        
  public GlobalParam checkRoot(String checkRoot) {
	  this.checkRoot = checkRoot;
		return this;
  }

    public <T> Object traverse(MtBuilder<T> b) {
        T t = b.create(null, null);

        if(min != -1)b.addProperty(t, "min", min);
        if(max != -1)b.addProperty(t, "max", max);

        ArrayList<Object> ll = new ArrayList<>(options.size());
        for(MtNode n : options) ll.add( n.traverse(b) );
        if(!ll.isEmpty()) b.addProperty(t,"nodes", ll);

        return t;
    }

    abstract class CountFilter implements AndOrFilter{
		protected int count = 0;

		public boolean checkRange(){
			if(min == -1 && max == -1) {
				return true;
			}
			if(max == -1) {
				return count >= min;
			}
			return min <= count && max >= count;
		}

		@Override
		public boolean accept(INodeTree.Item i) {
			return accept(i.getNode());
		}

		public abstract boolean accept(ITraverse tr);
	}

//	public class FlatFilter extends CountFilter {
//
//
//
//		@Override
//		public boolean accept(ITraverse t){
//			if(match(t)){
//				count ++;
//				return true;
//			}
//			return false;
//		}
//
//	}

	public class CountingFilter extends CountFilter {
		final List<INodeTree> stack; // = new LinkedList<>();
		public CountingFilter(List<INodeTree> stack) {
			this.stack = stack;
		}

	  @Override
	  public boolean accept(ITraverse node) {
		  if(flat && stack.size() > 1) {
			return true;
		}
	    //ITraverse node = i.getNode();
	    for(MtNode n : options) {
			if(n.match(node)){
			  boolean ret = false;
				if(checkRoot != null){
			  	String r = checkRoot;
			  	int chN = 0;
			    for(INodeTree x : stack){
			    	String tmp = x.getType().getName();
			    	if(!r.equals(tmp)){
			    		r = tmp;
			    		chN ++;
			    	}else if(chN == 0)
					 {
						chN = 4; // prvy musi byt invertnuty	        	
					}
			    }
			    ret = chN > 3;
				}
			  if(!ret) {
				count ++;
			}
			  return ret;	    
			}
		}
	    return true;
	  }

	}

	private boolean flat = false;
	public void flat(){
		flat = true;
	}

	boolean match(ITerm t){
		for(MtNode m : options) {
			if(m.match(t)) {
				return true;
			}
		}
		return false;
	}

  public CountFilter andOrFilter(List<INodeTree> stack){
	  return new CountingFilter(stack);
  }

}