package com.gratex.rqlAntlr.model;

import com.gratex.rqlAntlr.model.INodeTree.Item;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class Perdicate implements AndOrFilter {

	final boolean filter; 
	
	public Perdicate(){
		filter = false;
	}
	
	public Perdicate(boolean f){
		filter = f;
	}
	
	@Override
	public boolean accept(Item i) {
		if(filter) {
			return accept(i.getNode());
		}
		return !accept(i.getNode());
	}

	protected ITraverse actual;
		
	public boolean accept(ITraverse t){
		actual = t;
		return doAccept();		
	}
	
	protected abstract boolean doAccept();
	
	protected boolean forType(IOpType type){
		return forType(type.getName());
	}
	
	protected boolean forType(String type){
		if(actual instanceof IType tp){
            return type.equals(tp.getType().getName());
		}
		return false;
	}
	
	protected boolean forAttrName(String name){
		if(actual instanceof ICallOperator tp){
            if(tp.getArguments().isEmpty()) {
				return false;
			}
			IArgument arg = tp.getArguments().get(0);
			if(arg instanceof ITypedValue v){
                return Objects.equals(name, v.getValue(null));
			}
		}else if(actual instanceof IComparison c){
            return Objects.equals(name, c.getName());
		}
		return false;
	}
	
	public static String valueOf(ITypedValue tv){
		String val = tv.getValue(null);
		if(val != null){
			try { return org.springframework.web.util.UriUtils.decode(val, "UTF-8");
			} catch (Exception e) { throw new RuntimeException(e); }
		}
		return null;
	}

  public static List<String> valueOf(IArrayValue tv){
    List<String> ret = new ArrayList<>(tv.getValues().size());
    for(IValue v : tv.getValues()){
      if(v instanceof ITypedValue) {
		ret.add(valueOf((ITypedValue)v));
	}
    }
    return ret;
  }

	public static String binaryValue(ITraverse t){
		if(t instanceof IComparison c){
            IValue v = c.getValue();
			if(v instanceof ITypedValue tv){
                return valueOf(tv);
			}
		}else if(t instanceof ICallOperator tp){
            if(tp.getArguments().size() < 2) {
				return null;
			}
			IArgument arg = tp.getArguments().get(1);
			if(arg instanceof ITypedValue v){
                return valueOf(v);
			}
		}
		
		return null;
	}

  public static List<String> arrayValue(ITraverse t){
    if(t instanceof IComparison c){
        IValue v = c.getValue();
      if(v instanceof IArrayValue tv){
          return valueOf(tv);
      }
    }else if(t instanceof ICallOperator tp){
        if(tp.getArguments().size() < 2) {
		return null;
	}
      IArgument arg = tp.getArguments().get(1);
      if(arg instanceof IArrayValue v){
          return valueOf(v);
      }
    }

    return null;
  }

	public static String valueOf(ITraverse t, final String op, final String nm){
		List<ITraverse> fnds = t.lookup(new Perdicate(){
			@Override
			protected boolean doAccept() {
				return forType(op) && forAttrName(nm);
			}
		});
		
		if(fnds.isEmpty()) {
			return null;
		}
		return Perdicate.binaryValue(fnds.get(0));
	}
	
	public static List<String> arrayValue(ITraverse t, final String op, final String nm){
		List<ITraverse> fnds = t.lookup(new Perdicate(){
			@Override
			protected boolean doAccept() {
				return forType(op) && forAttrName(nm);
			}
		});
		
		if(fnds.isEmpty()) {
			return null;
		}
		return Perdicate.arrayValue(fnds.get(0));
	}

	public ITraverse filter(ITraverse t){
        if(t instanceof INodeTree tn){
            return tn.filter(this);
		}else if(t != null){
			if(filter) {
				return accept(t) ? t : null;
			}
			return !accept(t) ? t : null;
		}
        
		return null;
	}
	
	public ITraverse filterAll(ITraverse t){
		if(t instanceof INodeTree tn){
            return tn.filterAll(this);
		}else if(t != null){
			if(filter) {
				return accept(t) ? t : null;
			}
			return !accept(t) ? t : null;
		}
		return null;
	}

	public ITraverse replace(ITraverse node, ITraverse to){
		if(node instanceof INodeTree tn){
            return tn.replace(this, to);
		}else if(node != null){
			if(filter) {
				return accept(node) ? to : node;
			}
			return !accept(node) ? to : node;
		}
		return node;
	}

	
}
