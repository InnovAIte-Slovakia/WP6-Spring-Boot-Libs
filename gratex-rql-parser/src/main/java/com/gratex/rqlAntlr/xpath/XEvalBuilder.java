package com.gratex.rqlAntlr.xpath;

import com.gratex.rqlAntlr.RqlException;
import com.gratex.rqlAntlr.model.IOpType;
import com.gratex.rqlAntlr.model.ITraverse;
import com.gratex.rqlAntlr.model.JunctionFilter;
import com.gratex.rqlAntlr.model.Type;
import com.gratex.rqlAntlr.model.builder.AbstractOperatorBuilder;
import com.gratex.rqlAntlr.model.builder.IRqlContext;
import com.gratex.rqlAntlr.spring.RqlWebMvcConfigurationSupport;
import com.gratex.rqlAntlr.xpath.agregation.*;

import java.util.*;

public class XEvalBuilder extends XBuilder {

    final boolean isSelect;

	protected final AbstractOperatorBuilder<Contains, Object> contains = new AbstractOperatorBuilder<Contains, Object>() {

		public Contains createOperator(IOpType type, String name, Object value) {
			name = name.replace(".", "/");
			String val = unescapeObject(value).toString();
			return new Contains(name, val);
		}

		@Override
		public Contains createOperator(IOpType type, List<Object> value) {
			String nm = unescapeObject(value.get(0)).toString();
			nm = nm.replace(".", "/");
			Object val = unescapeObject(value.get(1));
			return new Contains(nm, val.toString());
		}
	};

	protected final AbstractOperatorBuilder<StartsWith, Object> startsWith = new AbstractOperatorBuilder<StartsWith, Object>() {

		public StartsWith createOperator(IOpType type, String name, Object value) {
			name = name.replace(".", "/");
			String val = unescapeObject(value).toString();
			return new StartsWith(name, val);
		}

		@Override
		public StartsWith createOperator(IOpType type, List<Object> value) {
			String nm = unescapeObject(value.get(0)).toString();
			nm = nm.replace(".", "/");
			Object val = unescapeObject(value.get(1));
			return new StartsWith(nm, val.toString());
		}
	};

    public XEvalBuilder(){
        this(true);
    }

	public XEvalBuilder(boolean isSelect){
        this.isSelect = isSelect;

		registerFactory(new AbstractOperatorBuilder<JunctionFilter, Object>() {
			@Override
			public JunctionFilter createOperator(IOpType type) {
				return new JunctionFilter(type){
					@Override
					protected Object join(IOpType type, List<Object> childs) {
						if(type == Type.and) {
							return new XAnd(childs);
						}
						if(type == Type.or) {
							return new XOr(childs);
						}
						throw new RqlException("Unsupported: "+type+" / "+childs).errorCode("operatorError");
					}
				};
			}
			@Override
			public void connect(IOpType parentType, JunctionFilter parent, Object child) {
				if(child instanceof XNode n){
                    if(n.order() == XNode.TRANSFORM){
						parent.add(n);
					}else{
						addXNode(n);
					}
				}else{
					throw new RqlException("Unsupported: "+parentType+" / "+child).errorCode("operatorError");
				}
			}
		}, Type.and, Type.or);

		registerFactory(new AbstractOperatorBuilder<Object, Object>() {
			@Override
			public Object createOperator(IOpType type) { return null; }

			@Override
			public void connect(IOpType parentType, Object parent, Object child) {
				String s = unescapeObject(child).toString();
				sort.add(s.replace(".", "/"));
			}
		}, Type.sort);

		registerFactory(new AbstractOperatorBuilder<Object, Object>() {
			@Override
			public Object createOperator(IOpType type) {
				return null;
			}
			@Override
			public void connect(IOpType parentType, Object parent, Object child) {
				String s = unescapeObject(child).toString();
				select.add(s.replace(".", "/"));
			}
		}, Type.select);

		registerFactory(new ToXpathBuilder(xElemMatch){
			@Override
			public Object createOperator(IOpType type, List<Object> value) {
				List<Object> a = new ArrayList<>(value.size());
				for(Object x : value){
					if(x instanceof XNode) {
						a.add(x);
					} else {
						a.add(unescapeObject(x).toString().replace(".", "/"));
					}
				}
				return super.createOperator(type, a);
			}
		}, Type.elemMatch);

		registerFactory(new AbstractOperatorBuilder<Object, Object>() {
			@Override
			public Object createOperator(IOpType type, List<Object> vals) {
				if(vals.isEmpty()){
					return new XGroup(select, new XSelect(select), Collections.emptyList());
				}else {
					Object value = vals.get(0);
					String path = unescapeObject(value).toString().replace(".", "/");
					return new XGroup(Collections.singletonList(path), new XSelect(path), Collections.emptyList());
				}
			}
		}, Type.distinct);

		//registerFactory(new ToXpathBuilder(xSelect), Type.select);
		registerFactory(new ToXpathBuilder(xIn), Type.in);
		registerFactory(new ToXpathBuilder(xNin), Type.nin);

		registerFactory(new ToXpathBuilder(xEq){
			@Override
			public Object createOperator(IOpType type, String name, Object value) {
				String nm = RqlWebMvcConfigurationSupport.SUPPORT().rewrite(name);
				if(nm != null && !nm.isEmpty()) {
					return null;
				}

				if(value instanceof List){
					value = unescapeList((List)value);
				}

				String pref = "";
				if(!name.startsWith("[]") && !(value instanceof List)) {
					pref = "[]";
				}

				return super.createOperator(type, pref+name, value);
			}

			@Override
			public Object createOperator(IRqlContext c, IOpType type, String name, Object value) {
				String nm = RqlWebMvcConfigurationSupport.SUPPORT().rewrite(name);
				if(nm != null && !nm.isEmpty()) {
					return null;
				}

				if(value instanceof List){
					value = unescapeList((List)value);
				}

				String pref = "";
				if(!name.startsWith("[]") && !(value instanceof List)) {
					pref = "[]";
				}

				return super.createOperator(c, type, pref+name, value);
			}

		}, Type.eq);
		registerFactory(new ToXpathBuilder(xNot), Type.not);

		registerFactory(new ToXpathBuilder(xNe), Type.ne);

		registerFactory(new ToXpathBuilder(xGt), Type.gt);
		registerFactory(new ToXpathBuilder(xGe), Type.ge);
		registerFactory(new ToXpathBuilder(xLt), Type.lt);
		registerFactory(new ToXpathBuilder(xLe), Type.le);

		registerFactory(new ToXpathBuilder(yLike){
			@Override
			public Object createOperator(IRqlContext c, IOpType type, String name, Object value) {
				String nm = RqlWebMvcConfigurationSupport.SUPPORT().rewrite(name);
				if(nm != null && !nm.isEmpty()) {
					return null;
				}

				if(value instanceof List){
					value = unescapeList((List)value);
				}

				String pref = "";
				if(!name.startsWith("[]") && !(value instanceof List)) {
					pref = "[]";
				}

				return super.createOperator(c, type, pref+name, value);
			}
		}, Type.like);

		registerFactory(contains, Type.contains);
		registerFactory(startsWith, Type.startsWith);

		registerFactory(new ToXpathBuilder(xLike){
            @Override
            public Object createOperator(IRqlContext c, IOpType type, List<Object> vals) {
                Object nmV = vals.get(0);
                if(nmV instanceof TypedValue) nmV = ((TypedValue)nmV).getString();

                ArrayList<Object> l = new ArrayList<>(vals.size());
                l.add(nmV.toString().replace(".", "/"));

                l.add(vals.get(1));
                if(vals.size() == 3) l.add(vals.get(2));

                return super.createOperator(c, type, l);
            }

            @Override
            public Object createOperator(IOpType type, List<Object> vals) {
                Object nmV = vals.get(0);
                if(nmV instanceof TypedValue) nmV = ((TypedValue)nmV).getString();

                ArrayList<Object> l = new ArrayList<>(vals.size());
                l.add(nmV.toString().replace(".", "/"));

                l.add(vals.get(1));
                if(vals.size() == 3) l.add(vals.get(2));

                return super.createOperator(type, l);
            }
        }, Type.rlike);
		registerFactory(new ToXpathBuilder(fLike), Type.flike);
		registerFactory(new AbstractOperatorBuilder<XIsNull, Object>() {
			@Override
			public XIsNull createOperator(IOpType type, List<Object> value) {
				String xp = unescapeObject(value.get(0)).toString();
				boolean nl = true;
				if(value.size() == 2) {
					nl = Boolean.parseBoolean(unescapeObject(value.get(1)).toString());
				}
				return new XIsNull(xp.replace(".", "/"), nl);
			}
		}, Type.exists);

		// one / first

		registerFactory(new AbstractOperatorBuilder<Object, Object>() {
			@Override
			public Object createOperator(IOpType type) {
				one = first = true;
				return null;
			}
		}, Type.one);

		registerFactory(new AbstractOperatorBuilder<Object, Object>() {
			@Override
			public Object createOperator(IOpType type) {
				first = true;
				return null;
			}
		}, Type.first);

    registerFactory(new AbstractOperatorBuilder<Object, Object>() {
        @Override
        public Object createOperator(IOpType type, List<Object> value) {
          Object tmp = value.isEmpty() ? "/" : value.get(0);
          String name = tmp instanceof TypedValue ? ((TypedValue)tmp).getString() : tmp.toString();

          String toName = null;
          if(value.size() == 2){
            tmp = value.get(1);
            toName = tmp instanceof TypedValue ? ((TypedValue)tmp).getString() : tmp.toString();
          }

          if(type == Type.max) {
			agregate.add(new XMax(name, toName));
		}
          if(type == Type.min) {
			agregate.add(new XMin(name, toName));
		}
          if(type == Type.sum) {
			agregate.add(new XSum(name, toName));
		}
          if(type == Type.count) {
			agregate.add(new XCount(name, toName));
		}

          return null;
        }
      }, Type.max, Type.min, Type.sum, Type.count);

    registerFactory(new AbstractOperatorBuilder<Object, Object>() {
			@Override
			public Object createOperator(IOpType type, List<Object> value) {

				limitCount ++;
				if(limitCount > 1) {
					throw new RqlException("limit can be used only once").httpStatus(400).errorCode("pagingError");
				}

				Object tmp = value.get(0);
				int limitValue = tmp instanceof TypedValue ? ((TypedValue)tmp).getInt() : Integer.parseInt(tmp.toString());

// Validate limit - must be positive integer (0 is not allowed)
			if (limitValue <= 0) {
				throw new RqlException("limit must be a positive integer").httpStatus(400).errorCode("pagingError");
			}

				limit = limitValue;

				if(value.size() == 2){
					tmp = value.get(1);
					int offsetValue = tmp instanceof TypedValue ? ((TypedValue)tmp).getInt() : Integer.parseInt(tmp.toString());

					// Validate offset - must be non-negative
					if (offsetValue < 0) {
						throw new RqlException("offset must be a non-negative integer").httpStatus(400).errorCode("pagingError");
					}

					offset = offsetValue;
				}
				return null;
			}
		}, Type.limit);

	}

	int limitCount = 0;

	protected int limit = -1;

	protected int limit(){
		return limit;
	}

	protected int offset = -1;

	protected int offset(){
		return offset;
	}

	private final List<ArgFunc> agregate = new ArrayList<>();

	@Override
	protected boolean first() {
		return false;
	}

	@Override
	protected boolean one() {
		return false;
	}

	private Object agregate(XApply a, Object o){
		if(o instanceof List){
			List<?> l = a == null ? (List<?>)o : a.applyAll( (List<?>)o );

			if(first){
				if(one && l.size() != 1) {
					throw new RqlException("The query's result set has more or less than one record in it").errorCode("resultError");
				}
				if(l.isEmpty()) {
					return null;
				}
				return l.get(0);
			}

		  if(limit() != -1){
			int lim = limit();
			int off = offset() == -1 ? 0 : offset();
			l = l.subList( Math.min(off, l.size()), Math.min(off+lim, l.size()));
		  }

		  if(!agregate.isEmpty()){

			if(agregate.size() == 1){
				ArgFunc f = agregate.get(0);
				if(f.toName() == null || f.toName().isEmpty()) {
					return f.apply(l);
				}
				Map<String, Object> m = new LinkedHashMap<>();
				m.put(f.toName(), f.apply(l));
				return m;
			  }else{
				Map<String, Object> m = new LinkedHashMap<>();
				for(ArgFunc f : agregate) {
					m.put(f.toName(), f.apply(l));
				}
				return m;
			  }

		  } else {
			return l;
		  }
    	}

    if(asList){
    	if(asListMode == 1){ // list
    		if(o == null) {
				return Collections.emptyList();
			} else if(o instanceof Collection) {
				return o;
			} else {
				return Collections.singletonList(o);
			}
    	}else if(asListMode == 2){ // map
    		if(o == null) {
				return new HashMap();
			}
    		return o;
    	}
    	if(o == null) {
			return Collections.emptyList();
		}
    	return o;
    }
		return o;
	}

	int mode = XNode.SORT;// OBJECT_SORT

	public XEvalBuilder postMode(){
		mode = XNode.OBJECT_SORT;
		return this;
	}

    protected final List<String> sort = new ArrayList<>();
    protected final List<String> select = new ArrayList<>();

    public XSelect xSelect(){
        if(select.isEmpty()) return null;
        return new XSelect(select);
    }

	public Object apply(ITraverse t, Object o){
		return apply(t, o, true);
	}

	public Object apply(ITraverse t, Object o, boolean filterPredicate){
		if(t == null) {
			return o;
		}

		Object tmp = traverse(t);
		if(tmp != null) {
			throw new RqlException("Unsupported: "+tmp).errorCode("operatorError");
		}

		XApply a = this.getApply();

		if(isSelect && !select.isEmpty()){
			if(a == null) {
				a = new XApply(new ArrayList<XNode>(), first, one);
			}
			a.add(new XSelect(select));
		}
		if(!sort.isEmpty()){
			if(a == null) {
				a = new XApply(new ArrayList<XNode>(), first, one);
			}
			a.add(new XSort(sort, mode));
		}

		if(a != null && o instanceof List<?> l){
            o = a.preApplyAll(l);
		}

		if(a == null) {
			return agregate(null, o);
		}

		if(o instanceof List<?> l){
            List<Object> al = new ArrayList<>(l.size());
			for(Object i : l){
				Object out = a.apply(i);
				if(out != null && filterPredicate){
					out = applyItem(out);
				}
				if(out != null) {
					al.add(out);
				}
			}
			// iba list ma zmysel sort-ovat
			return agregate(a, al);
		}

		return agregate(a, a.apply(o));
	}

	public Object applyItem(Object o){
		return o;
	}

}
