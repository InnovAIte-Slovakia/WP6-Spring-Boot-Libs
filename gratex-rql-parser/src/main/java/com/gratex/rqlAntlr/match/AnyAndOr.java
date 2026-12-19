package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.match.builder.MtBuilder;
import com.gratex.rqlAntlr.model.*;

import java.util.*;

public class AnyAndOr implements MtNode {

	private final String type;	
	private final MtNode forChild;

  public AnyAndOr(String type, GlobalParam p){
    this.type = type;
    this.forChild = null;
    options.add(p);
  }

	public AnyAndOr(String type, MtNode forChild) {
		this.type = type;
		this.forChild = forChild;
	}

    @Override
    public boolean match(ITerm t) {
        return match(t, true);
    }

	public boolean match(ITerm t, boolean opt) {
		if(forChild != null && forChild.match(t)){
      if(opt) {
		for(GlobalParam p : options) {
			if(!p.checkNone()) {
				return false;
			}
		}
	}
      return true;
    }
		
		if(t instanceof INodeTree tn){

            if(opt && !options.isEmpty()){
        final Deque<INodeTree> stack = new LinkedList<>();
        final List<INodeTree> nodes = new ArrayList<>();

        final List<GlobalParam.CountFilter> fl = new ArrayList<>(options.size());
          for(GlobalParam p : options) {
			fl.add(p.andOrFilter(nodes));
		}

            ITraverse tr = tn;

            if(!fl.isEmpty()) {
				tr = tn.filterAll( new AndOrFilter(){
				  @Override
				  public boolean accept(final INodeTree.Item i) {
				    nodes.clear(); // reverse
				    for(INodeTree n : stack) {
						nodes.add(n);
					}
				    Collections.reverse(nodes);

				      boolean ac = true;
				      for(AndOrFilter f : fl)
					 {
						if(!f.accept(i))
						 {
							ac = false; // nie break
						}
					}
				      return ac;
				  }
                }, stack);
			}

          if(forChild != null && tr == null)
		 {
			return false; // constaint only optional
		}
          for(GlobalParam.CountFilter f : fl) {
			if(!f.checkRange()) {
				return false;
			}
		}
          if(forChild != null ){
            if( tr != tn)
			 {
				return match(tr, false); // reduced
			}
          } else{
            if( tr != null)
			 {
				return match(tr, false); // reduced
			}
          }
      }

      if(!type.equals(tn.getType().getName())) {
		return false;
	}
			if(forChild != null) {
				for(INodeTree.Item i : tn.getItems()) {
					if(!forChild.match(i.getNode())) {
						return false;
					}
				}
			}

			return true;
		}else if(t instanceof ICallOperator co){
            if(forChild != null) {
				for(IArgument i : co.getArguments()) {
					if(!forChild.match(i)) {
						return false;
					}
				}
			}
			if(!type.equals(co.getType().getName())){
              if(forChild != null && forChild.match(co)) {
				return true;
			}
              if(opt) {
				for(GlobalParam p : options) {
					if(p.match(co)) {
						return true;
					}
				}
			}
              return false;
            }
			return true;
		}
		return false;
	}

    private final List<GlobalParam> options = new ArrayList<>();
    public void add(GlobalParam n){ options.add(n); }
    public void addWithPath(GlobalParam p) { options.add(p.checkRoot(this.type)); }

    @Override
    public <T> T traverse(MtBuilder<T> b) {
        T v = b.create(this, "list_"+type);
        b.addProperty(v, "head", forChild.traverse(b));

        ArrayList<Object> ll = new ArrayList<>(options.size());
        for(GlobalParam m : options) ll.add( m.traverse(b) );
        if(!ll.isEmpty()) b.addProperty(v, "tail", ll);
        return v;
    }
}
