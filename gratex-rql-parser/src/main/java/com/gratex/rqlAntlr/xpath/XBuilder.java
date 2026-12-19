package com.gratex.rqlAntlr.xpath;

import com.gratex.rqlAntlr.model.IOpType;
import com.gratex.rqlAntlr.model.ITraverse;
import com.gratex.rqlAntlr.model.Type;
import com.gratex.rqlAntlr.model.ValueType;
import com.gratex.rqlAntlr.model.builder.*;
import com.gratex.rqlAntlr.spring.RqlWebMvcConfigurationSupport;
import com.gratex.rqlAntlr.xpath.agregation.ArgFunc;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

public class XBuilder extends ListRqlBuilder<Object> implements IDateHandler{

	public XBuilder(){
		this(true);
	}
	
	protected final AbstractOperatorBuilder<XAnd, Object> xAnd;
	protected final AbstractOperatorBuilder<XOr, Object> xOr;
	protected final AbstractOperatorBuilder<XSelect, Object> xSelect;
	protected final AbstractOperatorBuilder<XList, Object> xList;
	protected final AbstractOperatorBuilder<XExclude, Object> xExclude;
	protected final AbstractOperatorBuilder<XMap, Object> xMap;
	protected final AbstractOperatorBuilder<XGroup, Object> xGroup;
	protected final AbstractOperatorBuilder<XExtract, Object> xExtract;
	protected final AbstractOperatorBuilder<XElemMatch, Object> xElemMatch;

	protected final AbstractOperatorBuilder<XListSort, Object> xListSort;
	protected final AbstractOperatorBuilder<XListFilter, Object> xListFilter;

	protected final AbstractOperatorBuilder<XNot, Object> xNot;
	
	protected final AbstractOperatorBuilder<XEq, Object> xEq;
	protected final AbstractOperatorBuilder<XNe, Object> xNe;
	protected final AbstractOperatorBuilder<XGe, Object> xGe;
	protected final AbstractOperatorBuilder<XGt, Object> xGt;
	protected final AbstractOperatorBuilder<XLe, Object> xLe;
	protected final AbstractOperatorBuilder<XLt, Object> xLt;
	
	protected final AbstractOperatorBuilder<XLike, Object> xLike;
	protected final AbstractOperatorBuilder<YLike, Object> yLike;
	protected final AbstractOperatorBuilder<XFlike, Object> fLike;
	
	protected final AbstractOperatorBuilder<XIn, Object> xIn;
	protected final AbstractOperatorBuilder<XNin, Object> xNin;
	
	protected final AbstractOperatorBuilder<XSort, Object> xSort;
	
	protected final AbstractOperatorBuilder<XIsNull, Object> xNull;

//	protected final AbstractOperatorBuilder<XGroovy, Object> xGroovy;

	public XBuilder(boolean urlDecode){
		super(urlDecode);
		
		registerFactory(xAnd = new AbstractOperatorBuilder<XAnd, Object>() {
			@Override
			public XAnd createOperator(IOpType type, List<Object> value) {
				value = unescapeList(value);
				return new XAnd(value);
			}			
		}, XType.xAnd);
		
		registerFactory(xOr = new AbstractOperatorBuilder<XOr, Object>() {
			@Override
			public XOr createOperator(IOpType type, List<Object> value) {
				value = unescapeList(value);
				return new XOr(value);
			}			
		}, XType.xOr);
		
		registerFactory(xSelect = new AbstractOperatorBuilder<XSelect, Object>() {
			@Override
			public XSelect createOperator(IOpType type, List<Object> value) {
				List<String> v = new ArrayList<>(value.size());
				for(Object o : value) {
					v.add(unescapeObject(o).toString());
				}
				return new XSelect(v);
			}		
		}, XType.xSelect);

		registerFactory(xList = new AbstractOperatorBuilder<XList, Object>() {
			@Override
			public XList createOperator(IOpType type, List<Object> value) {
				value = unescapeList(value);
				return new XList(value);
			}			
		}, XType.xList);
		
		registerFactory(xExclude = new AbstractOperatorBuilder<XExclude, Object>() {
			@Override
			public XExclude createOperator(IOpType type, List<Object> value) {
				value = unescapeList(value);
				return new XExclude(value);
			}			
		}, XType.xExclude);
		
		registerFactory(xSort = new AbstractOperatorBuilder<XSort, Object>() {
			@Override
			public XSort createOperator(IOpType type, List<Object> value) {
				List<String> v = new ArrayList<>(value.size());
				for(Object o : value) {
					v.add(unescapeObject(o).toString());
				}
				return new XSort(v);
			}			
		}, XType.xSort);

        registerFactory(xListSort = new AbstractOperatorBuilder<XListSort, Object>() {
            @Override
            public XListSort createOperator(IOpType type, List<Object> value) {
                List<String> v = new ArrayList<>(value.size());
                for(Object o : value) {
                    v.add(unescapeObject(o).toString());
                }
                return new XListSort(v);
            }
        }, XType.xListSort);

        registerFactory(xListFilter = new AbstractOperatorBuilder<XListFilter, Object>() {
            @Override
            public XListFilter createOperator(IOpType type, List<Object> value) {
                return new XListFilter(unescapeObject(value.get(0)).toString(), (XNode)value.get(1));
            }
        }, XType.xListFilter);

		registerFactory(xNull = new AbstractOperatorBuilder<XIsNull, Object>() {
			@Override
			public XIsNull createOperator(IOpType type, List<Object> value) {
				String xp = unescapeObject(value.get(0)).toString();
				boolean nl = false;
				if(value.size() == 2) {
					nl = Boolean.parseBoolean(unescapeObject(value.get(1)).toString());
				}
				return new XIsNull(xp, nl);
			}			
		}, XType.xNull);
		
		registerFactory(xIn = new AbstractOperatorBuilder<XIn, Object>() {
			@Override
			public XIn createOperator(IOpType type, String name, Object value) {
				if(value instanceof List){
					return new XIn(urlDecode(name), (List)value );
				}else{
					return new XIn(urlDecode(name), Collections.singletonList( value ) );
				}
			}			
		}, XType.xIn);
		
		registerFactory(xNin = new AbstractOperatorBuilder<XNin, Object>() {
			@Override
			public XNin createOperator(IOpType type, String name, Object value) {
				if(value instanceof List){
					return new XNin(urlDecode(name), (List)value );
				}else{
					return new XNin(urlDecode(name), Collections.singletonList(value ) );
				}
			}			
		}, XType.xNin);

		registerFactory(xMap = new AbstractOperatorBuilder<XMap, Object>() {
			@Override
			public XMap createOperator(IOpType type, List<Object> value) {
				value = unescapeList(value);
				return new XMap(value);
			}			
		}, XType.xMap);
		
//		registerFactory(xGroovy = new AbstractOperatorBuilder<XGroovy, Object>() {
//			@Override
//			public XGroovy createOperator(IOpType type, List<Object> value) {
//				value = unescapeList(value);
//				return new XGroovy(value.get(0).toString());
//			}
//		}, XType.xGroovy);

		registerFactory(xGroup = new AbstractOperatorBuilder<XGroup, Object>() {
			@Override
			public XGroup createOperator(IOpType type, List<Object> value) {
				List<String> v = new ArrayList<>(value.size());
				XNode n = null;
				List<ArgFunc> af = new ArrayList<>();
				for(Object o : value){
					if(o instanceof XNode) {
						n = (XNode)o;
					}else if(o instanceof ArgFunc) {
						af.add((ArgFunc)o);
					} else {
						v.add(unescapeObject(o).toString());
					}					
				}
				return new XGroup(v, n, af);
			}			
		}, XType.xGroup);
		
		registerFactory(xExtract = new AbstractOperatorBuilder<XExtract, Object>() {
			@Override
			public XExtract createOperator(IOpType type, List<Object> value) {
				XNode n = null;
				List<String> l = new ArrayList<>(value.size());
				for(Object o : value){
					if(o instanceof XNode) {
						n = (XNode)o;
					} else {
						l.add(unescapeObject(o).toString());
					}
				}
				return new XExtract(l, n);
			}			
		}, XType.xExtract);

		registerFactory(xElemMatch = new AbstractOperatorBuilder<XElemMatch, Object>() {
			@Override
			public XElemMatch createOperator(IOpType type, List<Object> value) {
				XNode n = null;
				String path = null;
				for(Object o : value){
					if(o instanceof XNode) {
						n = (XNode)o;
					} else {
						path = unescapeObject(o).toString();
					}
				}
				return new XElemMatch(path, n);
			}
		}, XType.xElemMatch);

		registerFactory(xNot = new AbstractOperatorBuilder<XNot, Object>() {
			@Override
			public XNot createOperator(IOpType type, List<Object> value) {
				return new XNot((XNode)value.get(0));
			}			
		}, XType.xNot);
		
		// == != < <= > >=
		
		registerFactory(xEq = new AbstractOperatorBuilder<XEq, Object>() {
			@Override
			public XEq createOperator(IOpType type, String name, Object value) {
//				value = unescape(value);
				return new XEq(urlDecode(name), value); 
			}			
		}, XType.xEq);
		
		registerFactory(xNe = new AbstractOperatorBuilder<XNe, Object>() {
			@Override
			public XNe createOperator(IOpType type, String name, Object value) {
//				value = unescape(value);
				return new XNe(urlDecode(name), value); 
			}			
		}, XType.xNe);

		registerFactory(xGt = new AbstractOperatorBuilder<XGt, Object>() {
			@Override
			public XGt createOperator(IOpType type, String name, Object value) {
//				value = unescape(value);
				return new XGt(urlDecode(name), value); 
			}			
		}, XType.xGt);
		
		registerFactory(xGe = new AbstractOperatorBuilder<XGe, Object>() {
			@Override
			public XGe createOperator(IOpType type, String name, Object value) {
//				value = unescape(value);
				return new XGe(urlDecode(name), value); 
			}			
		}, XType.xGe);
		
		registerFactory(xLt = new AbstractOperatorBuilder<XLt, Object>() {
			@Override
			public XLt createOperator(IOpType type, String name, Object value) {
//				value = unescape(value);
				return new XLt(urlDecode(name), value); 
			}			
		}, XType.xLt);
		
		registerFactory(xLe = new AbstractOperatorBuilder<XLe, Object>() {
			@Override
			public XLe createOperator(IOpType type, String name, Object value) {
//				value = unescape(value);
				return new XLe(urlDecode(name), value); 
			}			
		}, XType.xLe);
		
		registerFactory(xLike = new AbstractOperatorBuilder<XLike, Object>() {
			@Override
			public XLike createOperator(IOpType type, List<Object> value) {
//			public XLike createOperator(IOpType type, String name, Object value) {
				Object nm = unescapeObject(value.get(0));
				Object val = unescapeObject(value.get(1));
				Object opt = null;
				if(value.size() == 3) opt = unescapeObject(value.get(2));
				XLike l = new XLike(nm.toString(), val.toString(), opt == null ? null : opt.toString());
				RqlWebMvcConfigurationSupport.SUPPORT().onXLike(l);
				return l;
			}			
		}, XType.xLike);
		
		registerFactory(yLike = new AbstractOperatorBuilder<YLike, Object>() {
			@Override
			public YLike createOperator(IOpType type, String name, Object value) {
				value = unescapeObject(value);
				YLike l = new YLike(urlDecode(name), value.toString());
				RqlWebMvcConfigurationSupport.SUPPORT().onXLike(l);
				return l;
			}			
		}, XType.xrLike);

		registerFactory(fLike = new AbstractOperatorBuilder<XFlike, Object>() {
			@Override
			public XFlike createOperator(IOpType type, String name, Object value) {
				value = unescapeObject(value);
				XFlike l = new XFlike(urlDecode(name), value.toString());
				RqlWebMvcConfigurationSupport.SUPPORT().onXLike(l);
				return l;
			}
		}, XType.xfLike);

//		registerFactory(new IValueBuilder<String>() {
//			@Override
//			public String createValue(ValueType type, String value) {
//				return value;
//			}			
//		}, ValueType.string);
		
		// 2013-12-13T09:13:58.865Z
		
		registerFactory(new AbstractOperatorBuilder<String, Object>() {
			@Override
			public String createOperator(IOpType type, List<Object> value) {
				asList = true;
				if(value.size() == 1){
					String d = unescapeObject(value.get(0)).toString();
					if("list".equals(d)) {
						asListMode = 1;
					} else if("map".equals(d)) {
						asListMode = 2;
					}
				}
				return null;
			}			
		}, XType.asList);
		
		registerFactory(new AbstractOperatorBuilder<String, Object>() {
			@Override
			public String createOperator(IOpType type, List<Object> value) {
				return RqlWebMvcConfigurationSupport.SUPPORT().actualTime();
			}			
		}, XType.now);
		
		registerFactory(new AbstractOperatorBuilder<String, Object>() {
			@Override
			public String createOperator(IOpType type, List<Object> value) {
				String t = value.isEmpty() ? null : unescapeObject(value.get(0)).toString();
                return RqlWebMvcConfigurationSupport.SUPPORT().currentUser(t);
			}			
		}, XType.currentUser);
		
		registerFactory(new AbstractOperatorBuilder<String, Object>() {
			@Override
			public String createOperator(IOpType type, List<Object> value) {
				String d = unescapeObject(value.get(0)).toString();
				String p = value.size() > 1 ? unescapeObject(value.get(1)).toString() : "_/_/_ 0:0:0.0";
				return asDate(d, p);
			}			
		}, XType.toDate);
		
		registerFactory(new AbstractOperatorBuilder<String, Object>() {
			@Override
			public String createOperator(IOpType type, List<Object> value) {
				String d = RqlWebMvcConfigurationSupport.SUPPORT().actualTime();
				return asDate(d, "_/_/_");
			}			
		}, XType.today);
		
		registerFactory(new AbstractValueBuilder<Long>() {
			@Override
			public Long createValue(ValueType type, String value) {
				return Long.parseLong(value);
			}
			
		}, ValueType.number);
		
		registerFactory(new AbstractValueBuilder<Boolean>() {
			@Override
			public Boolean createValue(ValueType type, String value) {
				return Boolean.parseBoolean(value);
			}
			
		}, ValueType.bool);		
		
	}
	
	@Override
	public String asDate(String d, String p){
		return RqlWebMvcConfigurationSupport.SUPPORT().asDate(d, p);
	}
	
	protected boolean asList = false;
	
	/**
	 * if("list".equals(d)) asListMode = 1;
	 * if("map".equals(d)) asListMode = 2; */
	protected int asListMode = 0;
	
	protected boolean one = false;
	protected boolean first = false;
	
	protected List<Object> unescapeList(List<Object> x){
		List<Object> r = new ArrayList<>(x.size());
		for(Object o : x) {
			r.add(unescapeObject(o));
		}
		return r;
	}
	
	protected Object unescapeObject(Object x){
		if(x instanceof List<?>) {
			return unescapeList((List)x);
		}			
		if(x instanceof TypedValue) {
			return ((TypedValue)x).getString();
		}
		return x;
	}
	
//	private Object unescape(Object x){
//		if(x instanceof TypedValue) return ((TypedValue)x).get();
//		return x;
//	}
	
	private final List<XNode> roots = new ArrayList<>();
	protected void addXNode(XNode n){
		roots.add(n);
	}
	
	private XApply apply = null;

	protected boolean first(){
		return first;
	}

	protected boolean one(){
		return one;
	}

	public XApply getApply() { 
		if(apply == null && !roots.isEmpty() ) {
			apply = new XApply(roots, first(), one());
		}
		return apply; 
	}
	
	public Object traverse(ITraverse t){
		Object o = t.traverse(this);
		if(o instanceof XNode){
			roots.add((XNode)o);
			return null;
		}
		return o;
	}
	
	final static Pattern intRexp = Pattern.compile("^[-+]?[0-9]+$");
	final static Pattern numRexp = Pattern.compile("^[-+]?[0-9]+\\.?[0-9]+([eE][-+]?[0-9]+)?$");

  @Override
  public Object createValue(IOpType t,int index, ValueType type, String value) {
		value = urlDecode(value);
		return new TypedValue(t, index, type, value);
	}

  protected boolean autoRewrite = false;

  protected boolean isIn(IRqlContext c){
    return autoRewrite && c.isIn(XType.values());
  }

  protected IOpType reWrite(IOpType t){
    if(t == Type.eq) {
		return XType.xEq;
	}
    if(t == Type.ne) {
		return XType.xNe;
	}
    if(t == Type.lt) {
		return XType.xLt;
	}
    if(t == Type.gt) {
		return XType.xGt;
	}
    if(t == Type.le) {
		return XType.xLe;
	}
    if(t == Type.ge) {
		return XType.xGe;
	}
    if(t == Type.in) {
		return XType.xIn;
	}
    if(t == Type.nin) {
		return XType.xNin;
	}
    if(t == Type.like) {
		return XType.xLike;
	}
    if(t == Type.rlike) {
		return XType.xrLike;
	}
    if(t == Type.and) {
		return XType.xAnd;
	}
    if(t == Type.or) {
		return XType.xOr;
	}
    
    if(t == Type.exists) {
		return XType.xNull;
	}
    return t;
  }

  @Override
  public Object createOperator(IRqlContext c, IOpType type) {
    if(isIn(c)) {
		return super.createOperator(c, reWrite(type));
	}
    return super.createOperator(c, type);
  }

  @Override
  public Object createOperator(IRqlContext c, IOpType type, String name, Object bvalue) {
    if(isIn(c)) {
		return super.createOperator(c, reWrite(type), name, bvalue);
	}
    return super.createOperator(c, type, name, bvalue);
  }

  @Override
  public Object createOperator(IRqlContext c, IOpType type, List<Object> value) {
    if(isIn(c)) {
		return super.createOperator(c, reWrite(type), value);
	}
    return super.createOperator(c, type, value);
  }

  public class TypedValue{
		private final ValueType type;
		private final String value;
    private final IOpType opType;
    private final int index;

		public TypedValue(IOpType opType, int index, ValueType type, String value) {
			this.opType = opType;
			this.index = index;
			this.type = type;
			this.value = value;
		}
		
		public ValueType getType() { return type; }
		public String getString() { return value; }
		
		public long getLong() { return Long.parseLong(value); }
		public int getInt() { return Integer.parseInt(value); }
		
		public Boolean getBoolean() { return Boolean.parseBoolean(value); }
		
		public Object get(){
			IValueBuilder<?> b = convertors.get(type);
			if(b != null) {
				return b.createValue(opType, index, type, value);
			}
			
			// auto
			if(type == null){
				if("true".equals(value)) {
					return true;
				}
				if("false".equals(value)) {
					return false;
				}
				
				if(intRexp.matcher(value).matches()) {
					return Long.parseLong(value);
				}
				if(numRexp.matcher(value).matches()) {
					return new BigDecimal(value);
				}
			}
			return value;
		}

		@Override
		public String toString() {
			return value == null ? "" : value;
		}
		
	}
	
}
