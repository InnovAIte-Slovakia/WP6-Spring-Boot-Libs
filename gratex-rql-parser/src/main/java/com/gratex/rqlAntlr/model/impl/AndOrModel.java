package com.gratex.rqlAntlr.model.impl;

import com.gratex.rqlAntlr.Rql;
import com.gratex.rqlAntlr.RqlException;
import com.gratex.rqlAntlr.model.*;
import com.gratex.rqlAntlr.model.builder.IRqlBuilder;
import com.gratex.rqlAntlr.model.builder.RqlContext;

import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class AndOrModel extends AndOr implements INodeTree, IType{

	private final Rql rql;
//	private final boolean top;
	
	public AndOrModel(Rql rql, Object n) {
		this.rql = rql;
		items = new ArrayList<>();
		items.add(new Item(null, (ITraverse)n));		
//		this.top = top;
	}
	
	private AndOrModel(AndOrModel o, List<Item> itms){
		this.rql = o.rql;
		this.items = itms;
	}
	
	@Override
	public IOpType get(String name) {
		return rql.get(name);
	}
	
	private final List<Item> items; // = new ArrayList<Item>();

    @Override
	public ITraverse filter(AndOrFilter f){
		List<Item> fItems = new ArrayList<>(items.size());
		for(Item i : items) {
			if(f.accept(i)) {
				fItems.add(i);
			}
		}
		
		if(fItems.size() == items.size()) {
			return this;
		} else if(fItems.isEmpty()) {
			return null;
		} else if(fItems.size() == 1) {
			return fItems.get(0).getNode();
		}
		return new AndOrModel(this, fItems);
	}
    
    @Override
		public ITraverse replace(AndOrFilter f, ITraverse t) {
    	List<Item> fItems = new ArrayList<>(items.size());
  		for(Item i : items){
  			if(f.accept(i)) {
				fItems.add(new Item(i.getOp(), t));
			} else {
				fItems.add(i);
			}
  		}
  		return new AndOrModel(this, fItems);
  					
		}

    @Override
    public ITraverse replaceAll(AndOrModifier f) {
        List<Item> fItems = new ArrayList<>(items.size());
        for(Item i : items){
            if(i.getNode() instanceof INodeTree n){
                fItems.add(new Item(i.getOp(), n.replaceAll(f)));
            }else{
                ITraverse t = f.accept(i);
                if(t != null){
                    fItems.add(new Item(i.getOp(), t));
                } else {
                    fItems.add(i);
                }
            }
        }
        return new AndOrModel(this, fItems);
    }

    @Override
		public ITraverse replaceAll(final AndOrFilter f, final ITraverse t) {
  		    return replaceAll(new AndOrModifier() {
                @Override
                public ITraverse accept(Item i) {
                    if(f.accept(i)) return t;
                    return null;
                }
            });
		}

		@Override
		public ITraverse filterAll(AndOrFilter f) {
			return filterAll(f, null);
		}

		@Override
    public ITraverse filterAll(AndOrFilter f, Deque<INodeTree> stack){
			if(stack != null) {
				stack.push(this);
			}
        List<Item> fItems = new ArrayList<>(items.size());
        boolean changed = false;
        for(Item i : items) {
			if(f.accept(i)){
			    ITraverse n = i.getNode();
			    if(n instanceof INodeTree){
			        ITraverse tr = ((INodeTree)n).filterAll(f, stack);
			        if(tr == n) {
						fItems.add(i); // no change
					} else if(tr != null){
			            changed = true;
			            fItems.add(new Item(i.getOp(), tr));
			        }
			    } else {
					fItems.add(i);
				}
			}
		}
        if(stack != null) {
			stack.pop();
		}
        if(!changed && fItems.size() == items.size()) {
			return this;
		} else if(fItems.isEmpty()) {
			return null;
		} else if(fItems.size() == 1) {
			return fItems.get(0).getNode();
		}
        return new AndOrModel(this, fItems);
    }

	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	public List<Item> getItems() { return items; }
	
	@Override
	public void add(String op, Object node){
        switch (op) {
            case "&":
//			if(!top) rql.invalidateDnf();
                items.add(new Item(rql.get("and"), (ITraverse) node));
                break;
            case "|":
//			rql.invalidateDnf();
                items.add(new Item(rql.get("or"), (ITraverse) node));
                break;
            default:
                throw new RqlException("Undefined operator " + op).errorCode("operatorError");
        }
	}
	
	@Override
	public Object traverse(IRqlBuilder<?> b) {
		return traverse(b, new RqlContext(this));
	}

	@Override
	public IOpType getType() {
		for(Item i : items){
			IOpType tmp = i.getOp();
			if(tmp != null) {
				return tmp;
			}
		}
		return get("and");
	}
	
	@Override
	public Boolean isAfter(ITraverse t, IOpType... tp) {
		if(t == this) {
			return false;
		}
		IOpType q = getType();
		for(IOpType tmp : tp) {
			if(q == tmp) {
				return true;
			}
		}
		
		for(Item i : items){
			Boolean b = i.getNode().isAfter(t, tp);
			if(b != null) {
				return b;
			}
		}
		
		return null;
	}
	
	@Override
	public Boolean isBefore(ITraverse t, IOpType... tp) {
		if(t == this) {
			return false;
		}
		IOpType q = getType();
		for(IOpType tmp : tp) {
			if(q == tmp) {
				return true;
			}
		}
				
		for(int j = items.size() - 1; j >= 0; j--){
			Item i = items.get(j);
			Boolean b = i.getNode().isBefore(t, tp);
			if(b != null) {
				return b;
			}
		}
		
		return null;
	}
	
	@Override
	public Object traverse(IRqlBuilder<?> b, RqlContext c) {
		if (items.isEmpty()) {
			return null;
		}
		
		c.add(this);
		
		// and/or prediction // ma vzdy aspon 2
		if(items.size() > 1){
			IOpType rootType = items.get(1).getOp();
			
			if(rootType.isComparator() && rootType.isConnect()){
				List<Object> l = new ArrayList<>(items.size());
				
				for(Item i : items){
					Object o = i.getNode().traverse(b, c);
					if(o != null) {
						l.add(o);
					}
				}
				
				Object p = b.createOperator(c, rootType);
				for(Object o : l) {
					b.connect(c, rootType, p, o);
				}	
				
				c.remove();
				
				if(p instanceof JunctionFilter) {
					return ((JunctionFilter)p).resolve();
				}
				return p;
				
			}else if(rootType.isComparator()){
				Object p = b.createOperator(c, rootType);
				for(Item i : items){
					Object o = i.getNode().traverse(b, c);
					if(o != null) {
						b.connect(c, rootType, p, o);
					}	
				}
				
				c.remove();
				
				if(p instanceof JunctionFilter) {
					return ((JunctionFilter)p).resolve();
				}
				return p;
				
			}else if(rootType.isConnect()){
				List<Object> l = new ArrayList<>(items.size());
				for(Item i : items){
					Object o = i.getNode().traverse(b, c);
					if(o != null) {
						l.add(o);
					}					
				}
				
				Object o = b.createOperator(c, rootType, l);
				
				c.remove();
				
				if(o instanceof JunctionFilter) {
					return ((JunctionFilter)o).resolve();
				}
				return o;
			}			
		}
		
		IOpType rootType = null;
		Object act = null;
		
		for(Item i : items){
			Object o = i.getNode().traverse(b, c);
			if(o == null)
			 {
				continue; // skip empty
			}
			
			if( act == null ) {
				act = o;
			} else{
				IOpType t = i.getOp();				
				if(rootType != t){
					rootType = t;
					Object r = b.createOperator(c, t); // novy root
					b.connect(c, t, r, act);
					act = r;
				}
				b.connect(c, t, act, o); // pridaj do aktualneho
			}
		}
		
		c.remove();
		
		if(act instanceof JunctionFilter) {
			return ((JunctionFilter)act).resolve();
		}
		return act;
	}
	
	@Override
	public List<ITraverse> lookup(Perdicate p) {
		List<ITraverse> l = new ArrayList<>();
		if(p.accept(this)) {
			l.add(this);
		}
		for(Item i : items) {
			l.addAll(i.getNode().lookup(p));
		}
		return l;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		for(Item i : items){
			IOpType t = i.getOp();
			if(t != null) {
                if("and".equals(t.getName())) sb.append("&");
                else if("or".equals(t.getName())) sb.append("|");
			}
			sb.append(i.getNode().toString());
		}
		return sb.toString();
	}
	
}
