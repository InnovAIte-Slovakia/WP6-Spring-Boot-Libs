package com.gratex.rqlAntlr.mongo;

import com.gratex.bl.database.IsSql;
import com.gratex.rqlAntlr.RqlException;
import com.gratex.rqlAntlr.model.*;
import com.gratex.rqlAntlr.model.builder.AbstractOperatorBuilder;
import com.gratex.rqlAntlr.model.builder.IRqlContext;
import com.gratex.rqlAntlr.mongo.conf.FieldInfo;
import com.gratex.rqlAntlr.mongo.conf.TypeInfo;
import com.gratex.rqlAntlr.mongo.func.AgregateFunc;
import com.gratex.rqlAntlr.mongo.func.AgregateMax;
import com.gratex.rqlAntlr.mongo.func.AgregateMin;
import com.gratex.rqlAntlr.mongo.func.AgregateSum;
import com.gratex.rqlAntlr.mongo.spring.RqlMongoConfigurationSupport;
import com.gratex.rqlAntlr.xpath.*;
//import com.mongodb.Document;

//import com.mongodb.DBObject;
import org.bson.BsonDocument;
import org.bson.Document;
import org.bson.types.BasicBSONList;

import java.util.*;

public class MongoBuilder extends XBuilder{

	final boolean isSql = new BsonDocument() instanceof IsSql;

	protected Object getValue(TypeInfo i, String name, Object value){
		if(value instanceof TypedValue tv){ // ak sa poslal typ
            if(tv.getType() != null) return tv.get();
			
			FieldInfo a = i == null ? null : i.path(name);
			
			if(a != null){
				if("com.gratex.bl.framework.pattern.RefCodeTable".equals(a.typeClass().getName())) return tv.getString();
				if(String.class.equals(a.typeClass())) return tv.getString();
				if(Long.class.equals(a.typeClass())) return tv.getLong();
				if(Integer.class.equals(a.typeClass())) return tv.getInt();
				if(Boolean.class.equals(a.typeClass())) return tv.getBoolean();
				if(java.util.UUID.class.equals(a.typeClass())) return java.util.UUID.fromString(tv.getString());
			}
			
			return tv.getString();
		}
		
		FieldInfo a = i == null ? null : i.path(name);
		if(a != null){
//			if(List.class.equals(a.collectionClass())){
//				if(value instanceof List<?>){
//					List l = (List)value;
//					List ll = new ArrayList(l.size());
//					for(Object tmp : l){
//						if(String.class.equals(a.typeClass())) ll.add( tmp instanceof TypedValue ? ((TypedValue)tmp).getString() : tmp.toString());
//						else if(Long.class.equals(a.typeClass())) ll.add( tmp instanceof TypedValue ? ((TypedValue)tmp).getLong() : Long.parseLong(tmp.toString()));
//						else if(Integer.class.equals(a.typeClass())) ll.add( tmp instanceof TypedValue ? ((TypedValue)tmp).getInt() :  Integer.parseInt(tmp.toString()));
//						else if(Boolean.class.equals(a.typeClass())) ll.add( tmp instanceof TypedValue ? ((TypedValue)tmp).getBoolean() :  Boolean.parseBoolean(tmp.toString()));
//						else ll.add( unescapeGet(tmp) );
//					}
//					return ll;	
//				}else{
//					if(String.class.equals(a.typeClass())) return value instanceof TypedValue ? ((TypedValue)value).getString() : value.toString();
//					if(Long.class.equals(a.typeClass())) return value instanceof TypedValue ? ((TypedValue)value).getLong() : Long.parseLong(value.toString());
//					if(Integer.class.equals(a.typeClass())) return value instanceof TypedValue ? ((TypedValue)value).getInt() : Integer.parseInt(value.toString());
//					if(Boolean.class.equals(a.typeClass())) return value instanceof TypedValue ? ((TypedValue)value).getBoolean() : Boolean.parseBoolean(value.toString());
//				}
//			}else{
			if(value instanceof List<?>){
				List l = (List)value;
				List ll = new ArrayList(l.size());
				for(Object tmp : l){
					if(String.class.equals(a.typeClass())) ll.add( tmp instanceof TypedValue ? ((TypedValue)tmp).getString() : tmp.toString());
					else if(Long.class.equals(a.typeClass())) ll.add( tmp instanceof TypedValue ? ((TypedValue)tmp).getLong() : Long.parseLong(tmp.toString()));
					else if(Integer.class.equals(a.typeClass())) ll.add( tmp instanceof TypedValue ? ((TypedValue)tmp).getInt() :  Integer.parseInt(tmp.toString()));
					else if(Boolean.class.equals(a.typeClass())) ll.add( tmp instanceof TypedValue ? ((TypedValue)tmp).getBoolean() :  Boolean.parseBoolean(tmp.toString()));
					else if(java.util.UUID.class.equals(a.typeClass())) ll.add( tmp instanceof TypedValue ? java.util.UUID.fromString(((TypedValue)tmp).getString()) : java.util.UUID.fromString(tmp.toString()));
					else ll.add( unescapeObject(tmp) );
				}
				return ll;
			}else{
				if(String.class.equals(a.typeClass())) return value.toString();
				if(Long.class.equals(a.typeClass())) return Long.parseLong(value.toString());
				if(Integer.class.equals(a.typeClass())) return Integer.parseInt(value.toString());
				if(Boolean.class.equals(a.typeClass())) return Boolean.parseBoolean(value.toString());
				if(java.util.UUID.class.equals(a.typeClass())) return java.util.UUID.fromString(value.toString());
			}
//			}
		}
		
		if(value instanceof List<?>){
			return unescapeList((List)value);
		}
		
		return value;
	}
	
	protected final FilterHandler filterHandler;
	protected final IDateHandler dh;
	
	@Override
	public String asDate(String d, String p) {
		if(dh != null) return dh.asDate(d, p);
		return super.asDate(d, p);
	}

	public MongoBuilder(){
		this(null, null, null);
	}
	
	public MongoBuilder(IDateHandler dh){
		this(null, null, dh);
	}
	
	public MongoBuilder(FilterHandler dh){
		this(null, dh, null);
	}
	
	public MongoBuilder(TypeInfo i){
		this(i, null, null);
	}
	
	public MongoBuilder(TypeInfo i, IDateHandler fh){
		this(i, null, fh);
	}
	
	public MongoBuilder(FilterHandler fh, IDateHandler dh){
		this(null, fh, dh);
	}
	
	public MongoBuilder(TypeInfo i, FilterHandler fh){
		this(i, fh, null);
	}

	String getName(IRqlContext ctx, String nm){
		if(ctx != null){
			for(ITraverse t : ctx.stack()){
				if(t instanceof ICallOperator){
					if( ((ICallOperator) t).getType() == Type.elemMatch){
						ITypedValue aNm = (ITypedValue)((ICallOperator) t).getArguments().get(0);
						String pref = aNm.getValue( this::valueCallback );
						nm = pref+"."+nm;
					}
				}
			}
		}
		return nm;
	}

	int limitCount = 0;

	public MongoBuilder(final TypeInfo i, FilterHandler fh, IDateHandler dh){
    autoRewrite = true;
    this.dh = dh;
    
		this.filterHandler = fh == null ? RqlMongoConfigurationSupport.SUPPORT().getFilterHandler() : fh;
		
		registerFactory(new AbstractOperatorBuilder<Document, Object>() {
			@Override
			public Document createOperator(IRqlContext ctx, IOpType type, String name, Object value) {
				//if(value instanceof TypedValue) value = ((TypedValue)value).get();
				String nm = RqlMongoConfigurationSupport.SUPPORT().rewrite(name);
				if(nm != null && !nm.isEmpty()) return null;
				
				Object v = getValue(i, name, value);
				if(Collections.EMPTY_LIST.equals(v)){
					return new Document(checkName(name), new Document("$size", 0));
				}
				
//				if(i != null){
					//FilterHandler h = RqlMongoConfigurationSupport.SUPPORT().getFilterHandler();
				if(filterHandler != null){
					ICustomHandler ch = filterHandler.unApply(Type.eq, i, getName(ctx, name), name);
					if(ch != null) return new Document(checkName(ch.name()), ch.unapply(v) );
				}
//				}
				
				return new Document(checkName(name), v);
			}			
		}, Type.eq);
		
		registerFactory(new AbstractOperatorBuilder<Document, Object>() {
			@Override
			public Document createOperator(IRqlContext ctx, IOpType type, String name, Object value) {
				String nm;
				if(type == Type.le) nm = "$lte";
				else if(type == Type.ge) nm = "$gte";
				else nm = "$"+type.getName();
				
//				if(i != null){
//					FilterHandler h = RqlMongoConfigurationSupport.SUPPORT().getFilterHandler();
				if(filterHandler != null){
					ICustomHandler ch = filterHandler.unApply(type, i, getName(ctx, name), name);
					if(ch != null) return new Document(checkName(ch.name()), new Document(nm, ch.unapply(getValue(i, name, value))) );
				}
//				}
				
				return new Document(checkName(name), new Document(nm, getValue(i, name, value)));
			}			
		}, Type.ne, Type.lt, Type.gt, Type.le, Type.ge);
		
		registerFactory(new AbstractOperatorBuilder<Document, Object>() {
			
			private List asList(Object o){
				if(o instanceof List) return (List)o;
				return Collections.singletonList(o);
			}
			
			@Override
			public Document createOperator(IRqlContext ctx, IOpType type, String name, Object value) {
				String nm = "$"+type.getName();
				
//				if(i != null){
					//FilterHandler h = RqlMongoConfigurationSupport.SUPPORT().getFilterHandler();
				if(filterHandler != null){
					ICustomHandler ch = filterHandler.unApply(type, i, getName(ctx, name), name);
					Object val = getValue(i, name, value);
					if(ch != null && val instanceof List<?> ll){
                        List<Object> nl = new ArrayList<>(ll.size());
						for(Object o : ll) nl.add(ch.unapply(o));
						return new Document(checkName(ch.name()), new Document(nm, asList( nl ) ));
					}
				}
//				}
				
				return new Document(checkName(name), new Document(nm, asList( getValue(i, name, value) ) ));
			}			
		}, Type.in, Type.nin);
		
		registerFactory(new AbstractOperatorBuilder<Document, Object>() {
			@Override
			public Document createOperator(IOpType type, String name, Object value) {
				if(value instanceof TypedValue) value = ((TypedValue)value).getString();
				
				if(filterHandler != null){
					ICustomHandler ch = filterHandler.unApply(Type.like, i, name, name);
					if(ch != null) {
						
						Object val = ch.unapply(value);
						if(val == null) val = value;
						
						String nm = ch.name();
						if(nm == null || nm.isEmpty()) nm = name;
						
						Document r = new Document();
						r.put("$regex", RqlMongoConfigurationSupport.SUPPORT().regexStart()+ YLike.escape(val.toString()) + RqlMongoConfigurationSupport.SUPPORT().regexEnd() );
						r.put("$options", "i");
						return RqlMongoConfigurationSupport.SUPPORT().onRlike(Type.like, i, new Document(checkName(nm), r), validator);// regex
					}
				}
				
				Document r = new Document();
				r.put("$regex", RqlMongoConfigurationSupport.SUPPORT().regexStart()+ YLike.escape(value.toString()) + RqlMongoConfigurationSupport.SUPPORT().regexEnd() );
				r.put("$options", "i");
				return RqlMongoConfigurationSupport.SUPPORT().onRlike(Type.like, i, new Document(checkName(name), r), validator );// regex
			}			
		}, Type.like);

		registerFactory(new AbstractOperatorBuilder<Document, Object>() {
			@Override
			public Document createOperator(IOpType type, String name, Object value) {
				if(value instanceof TypedValue) value = ((TypedValue)value).getString();

				if(filterHandler != null){
					ICustomHandler ch = filterHandler.unApply(Type.contains, i, name, name);
					if(ch != null) {

						Object val = ch.unapply(value);
						if(val == null) val = value;

						String nm = ch.name();
						if(nm == null || nm.isEmpty()) nm = name;

						Document r = new Document();
						r.put("$regex", Contains.escape(val.toString()));
//						r.put("$options", "i");
						return RqlMongoConfigurationSupport.SUPPORT().onRlike(Type.contains, i, new Document(checkName(nm), r) , validator);// regex
					}
				}

				Document r = new Document();
				r.put("$regex", Contains.escape(value.toString()));
//				r.put("$options", "i");
				return RqlMongoConfigurationSupport.SUPPORT().onRlike(Type.contains, i, new Document(checkName(name), r), validator );// regex
			}
		}, Type.contains);

		registerFactory(new AbstractOperatorBuilder<Document, Object>() {
			@Override
			public Document createOperator(IOpType type, String name, Object value) {
				if(value instanceof TypedValue) value = ((TypedValue)value).getString();

				if(filterHandler != null){
					ICustomHandler ch = filterHandler.unApply(Type.startsWith, i, name, name);
					if(ch != null) {

						Object val = ch.unapply(value);
						if(val == null) val = value;

						String nm = ch.name();
						if(nm == null || nm.isEmpty()) nm = name;

						Document r = new Document();
						r.put("$regex", "^"+StartsWith.escape(val.toString()));
//						r.put("$options", "i");
						return RqlMongoConfigurationSupport.SUPPORT().onRlike(Type.startsWith, i, new Document(checkName(nm), r), validator );// regex
					}
				}

				Document r = new Document();
				r.put("$regex", "^"+StartsWith.escape(value.toString()) );
//				r.put("$options", "i");
				return RqlMongoConfigurationSupport.SUPPORT().onRlike(Type.startsWith, i, new Document(checkName(name), r) , validator);// regex
			}
		}, Type.startsWith);

		registerFactory(new AbstractOperatorBuilder<Document, Object>() {

			private String option(String opt){
				if("uc".equals(opt)) return "i";
				if("lc".equals(opt)) return "i";
				if("l".equals(opt)) return null;
				if("u".equals(opt)) return null;
				return opt;
			}

            @Override
            public Document createOperator(IOpType type, List<Object> vals) {
                Object nmV = vals.get(0);
                if(nmV instanceof TypedValue) nmV = ((TypedValue)nmV).getString();
                String name = nmV.toString();

                Object value = vals.get(1);
				if(value instanceof TypedValue) value = ((TypedValue)value).getString();
				
				if(filterHandler != null){
					ICustomHandler ch = filterHandler.unApply(Type.rlike, i, name, name);
					if(ch != null) {
						
						Object val = ch.unapply(value);
						if(val == null) val = value;
						
						String nm = ch.name();
						if(nm == null || nm.isEmpty()) nm = name;
						
						Document r = new Document();
						r.put("$regex", val.toString());
						if(vals.size() == 2) r.put("$options", "i");
                        else{
                            nmV = vals.get(2);
                            if(nmV instanceof TypedValue) nmV = ((TypedValue)nmV).getString();
                            String opt = nmV.toString();
                            if(!opt.isEmpty()){
								String nopt = option(opt);
								if(nopt != null) r.put("$options", nopt);
							}
                        }
						return RqlMongoConfigurationSupport.SUPPORT().onRlike(Type.rlike, i, new Document(checkName(nm), r) , validator);// regex
					}
				}
				
				Document r = new Document();
				r.put("$regex", value.toString());
                if(vals.size() == 2) r.put("$options", "i");
                else{
                    nmV = vals.get(2);
                    if(nmV instanceof TypedValue) nmV = ((TypedValue)nmV).getString();
                    String opt = nmV.toString();
                    if(!opt.isEmpty()) {
						String nopt = option(opt);
                    	if(nopt != null) r.put("$options", nopt);
					}
                }
				return RqlMongoConfigurationSupport.SUPPORT().onRlike(Type.rlike, i, new Document(checkName(name), r), validator );// regex
			}			
		}, Type.rlike);
		
		registerFactory(new AbstractOperatorBuilder<Document, Object>() {
			@Override
			public Document createOperator(IOpType type, String name, Object value) {
				if(value instanceof TypedValue) value = ((TypedValue)value).getString();
				
				String preff = RqlMongoConfigurationSupport.SUPPORT().hasFuzzy() ? "*" : "";
				
				if(filterHandler != null){
					ICustomHandler ch = filterHandler.unApply(Type.flike, i, name, name);
					if(ch != null) {
						
						Object val = ch.unapply(value);
						if(val == null) val = value;
						
						String nm = ch.name();
						if(nm == null || nm.isEmpty()) nm = name;
						
						Document r = new Document();
						r.put("$regex", preff+val.toString());

						if(isSql) r.put("$options", "f");
						else r.put("$options", "i");

						return RqlMongoConfigurationSupport.SUPPORT().onRlike(Type.flike, i, new Document(checkName(nm), r), validator );// regex
					}
				}
				
				Document r = new Document();
				r.put("$regex", preff+value.toString());
				r.put("$options", "i");

				if(isSql) r.put("$options", "f");
				else r.put("$options", "i");

				return RqlMongoConfigurationSupport.SUPPORT().onRlike(Type.flike, i, new Document(checkName(name), r), validator );// regex
			}			
		}, Type.flike);
		
		registerFactory(new AbstractOperatorBuilder<Document, Object>() {
			@Override
			public Document createOperator(IOpType type, List<Object> vals) {
				Object value= vals.get(0);
				if(value instanceof TypedValue) value = ((TypedValue)value).getString();
				
				// { $text: { $search: "coffee" } }
				return new Document("$text", new Document("$search", value.toString()));// $text
			}			
		}, Type.text);
		
		registerFactory(new AbstractOperatorBuilder<Object, Object>() {
			@Override
			public Object createOperator(IOpType type, List<Object> value) {

				limitCount ++;
				if(limitCount > 1){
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
		
		registerFactory(new AbstractOperatorBuilder<JunctionFilter, Object>() {
			@Override
			public JunctionFilter createOperator(IOpType type) {
				return new JunctionFilter(type, new BasicBSONList()){
					@Override
					protected Object join(IOpType type, List<Object> childs) {
						return new Document("$"+type.getName(), childs);
					}					
				};
			}
			@Override
			public void connect(IOpType parentType, JunctionFilter parent, Object child) {
				if(child instanceof XNode){
					addXNode((XNode)child);
				}else{
					parent.add(child);
				}
			}			
		}, Type.and, Type.or);
		
		registerFactory(new AbstractOperatorBuilder<Object, Object>() {
			@Override
			public Object createOperator(IOpType type) { return null; }

			private String rename(String name){
				if(filterHandler != null) {
					ICustomHandler ch = filterHandler.unApply(Type.sort, i, name, name);
					if (ch != null) {
						String nm = ch.name();
						if(nm != null) return nm;
					}
				}
				return name;
			}

            @Override
            public void connect(IRqlContext c, IOpType parentType, Object parent, Object child) {
                Document l = sort;

			    for(ITraverse t : c.stack()) if(t instanceof ICallOperator op){
                    if(op.getType() == Type.lookup){

                        String key = op.getArguments().get(0).toString();
                        l = lookupSort.get(key);
                        if(l == null){
                            l = new Document();
                            lookupSort.put(key, l);
                        }
                    }
                }

				String s = child instanceof TypedValue ? ((TypedValue)child).getString() : child.toString();

                if (s.startsWith("+")) {
                    l.put(rename(s.substring(1)), 1);
                } else if (s.startsWith("-")) {
                    l.put(rename(s.substring(1)), -1);
                } else {
                    l.put(rename(s), 1);
                }
            }
		}, Type.sort);
		
		registerFactory(new AbstractOperatorBuilder<Object, Object>() {
			@Override
			public Object createOperator(IOpType type) {
				return null;
			}

			@Override
			public void connect(IRqlContext c, IOpType parentType, Object parent, Object child) {
				List<String> sel = select;

				for(ITraverse t : c.stack()) if(t instanceof ICallOperator op){
                    if(op.getType() == Type.lookup){

						String key = op.getArguments().get(0).toString();
						sel = lookupSelect.get(key);
						if(sel == null){
							sel = new ArrayList<>();
							lookupSelect.put(key, sel);
						}
					}
				}

				String s = child instanceof TypedValue ? ((TypedValue)child).getString() : child.toString();
				sel.add(s);
			}
		}, Type.select);


        registerFactory(new AbstractOperatorBuilder<Object, Object>() {
            @Override
            public Object createOperator(IOpType type) {
                return null;
            }
            @Override
            public void connect(IOpType parentType, Object parent, Object child) {}
        }, Type.filter);

		registerFactory(new AbstractOperatorBuilder<Object, Object>() {
			@Override
			public Object createOperator(IOpType type, List<Object> value) {
				Object tmp = value.get(0);
				
				String name = tmp instanceof TypedValue ? ((TypedValue)tmp).getString() : tmp.toString();
				
				tmp = value.get(1);
				int size = tmp instanceof TypedValue ? ((TypedValue)tmp).getInt() : Integer.parseInt( tmp.toString() );
								
				return new Document(checkName(name), new Document("$size", size));
			}
		}, Type.size);
		
		registerFactory(new AbstractOperatorBuilder<Object, Object>() {
			@Override
			public Object createOperator(IOpType type, List<Object> value) {
				Object tmp = value.get(0);
				
				String name = tmp instanceof TypedValue ? ((TypedValue)tmp).getString() : tmp.toString();
				boolean exist = true;
				
				if(value.size() == 2){
					tmp = value.get(1);
					exist = Boolean.parseBoolean( tmp instanceof TypedValue ? ((TypedValue)tmp).getString() : tmp.toString() );
				}
				
				return new Document(checkName(name), new Document("$exists", exist));
			}
		}, Type.exists);

		registerFactory(new AbstractOperatorBuilder<Object, Object>() {
			@Override
			public Object createOperator(IOpType type, List<Object> value) {
			return new Document("$not", value.get(0));
			}
		}, Type.not);

    registerFactory(new AbstractOperatorBuilder<Object, Object>() {
      @Override
      public Object createOperator(IOpType type, List<Object> value) {
      	Object tmp = value.get(0);
      	String name = tmp instanceof TypedValue ? ((TypedValue)tmp).getString() : tmp.toString();
        
      	return new Document(name, new Document("$elemMatch", value.get(1)));
      }
    }, Type.elemMatch);

        registerFactory(new AbstractOperatorBuilder<Object, Object>() {
            @Override
            public Object createOperator(IOpType type, List<Object> value) {
                Object tmp = value.get(0);
                String name = tmp instanceof TypedValue ? ((TypedValue)tmp).getString() : tmp.toString();

                boolean innerJoin = true;

				Document cnd = null;
				for(Object o : value.subList(1, value.size())){
					if(o instanceof Document){
						cnd = (Document)o;
					}else if(o instanceof TypedValue tv){
                        innerJoin = tv.getBoolean();
					}else if(o instanceof Boolean){
						innerJoin = (Boolean)o;
					}else if(o instanceof String){
						innerJoin = Boolean.parseBoolean(o.toString());
					}
				}

                lookup.add(new Lookup(name, cnd, lookupSort.get(name), innerJoin));  //, lookupSelect.get(name)

                return null;
            }
        }, Type.lookup);

		registerFactory(new AbstractOperatorBuilder<Object, Object>() {
			@Override
			public Object createOperator(IOpType type, List<Object> value) {
				Object tmp = value.get(0);
				String name = tmp instanceof TypedValue ? ((TypedValue)tmp).getString() : tmp.toString();
				
				String toName; // = value.size() == 2 ? value.get(1).toString() : name;
				if(value.size() == 2){
					tmp = value.get(1);
					toName = tmp instanceof TypedValue ? ((TypedValue)tmp).getString() : tmp.toString();
				}else{
					toName = name;
				}
				
				if(type == Type.sum){
					aggregates.add(new AgregateSum(name, toName));
				}else if(type == Type.min){
					aggregates.add(new AgregateMin(name, toName));
				}else if(type == Type.max){
					aggregates.add(new AgregateMax(name, toName));
				}
				return null;
			}			
		}, Type.sum, Type.min, Type.max);
		
		registerFactory(new AbstractOperatorBuilder<Object, Object>() {
			@Override
			public Object createOperator(IOpType type, List<Object> value) {
				count = true;
				return null;
			}
		}, Type.count);
		
		registerFactory(new AbstractOperatorBuilder<Object, Object>() {
			@Override
			public Object createOperator(IOpType type) {
				first = one = true;
				return null;
			}
		}, Type.one);

		registerFactory(new AbstractOperatorBuilder<Object, Object>() {
			@Override
			public Object createOperator(IOpType type, List<Object> vals) {

				if(!vals.isEmpty()) {
					distinct = true;

					Object value = vals.get(0);
					if (value instanceof TypedValue) value = ((TypedValue) value).getString();
					select.add(value.toString());
				}else{
					distinctSelect = true;
				}

				return null;
			}
		}, Type.distinct);

		registerFactory(new AbstractOperatorBuilder<Object, Object>() {
			@Override
			public Object createOperator(IOpType type) {
				first = true;
				return null;
			}
		}, Type.first);
		
//		registerFactory(new IValueBuilder<Long>() {
//			@Override
//			public Long createValue(ValueType type, String value) {
//				return Long.parseLong(value);
//			}
//			
//		}, ValueType.number);
//		
//		registerFactory(new IValueBuilder<Boolean>() {
//			@Override
//			public Boolean createValue(ValueType type, String value) {
//				return Boolean.parseBoolean(value);
//			}
//			
//		}, ValueType.bool);		
	}
	
	boolean count = false;
	public boolean isCount() { return count; }

	boolean distinct = false;
	public boolean isDistinct() { return distinct; }

	boolean distinctSelect = false;
	public boolean isDistinctSelect() { return distinctSelect; }

	boolean one = false;
	public boolean isOne() { return one; }

	boolean first = false;
	public boolean isFirst() { return first; }
	
	final List<AgregateFunc> aggregates = new ArrayList<>();
	public List<AgregateFunc> getAggregates() { return aggregates; }
	
	final List<String> select = new ArrayList<>();
	public List<String> getSelectFields(){ return select; }
	public Document getSelect() { 
		if(select.isEmpty()) return null;
		Document o = new Document();
		for(String s : select) o.put(s, 1);
//		for(Document s : sort){
//			String k = s.keySet().iterator().next();
//			if(!select.contains(k)) o.put(k, -1); 
//		}
		return o;
	}

    final Map<String, Document> lookupSort = new HashMap<>();
    final Map<String, List<String>> lookupSelect = new HashMap<>();

    final List<Lookup> lookup = new ArrayList<>();
    public List<Lookup> getLookup () { return lookup.isEmpty() ? null : lookup; }

	final Document sort = new Document();
	public Document getSort() { return sort; }
	
	public Set<String> getSortSelectDif(){
		if(select.isEmpty() || sort.isEmpty()) return null;
		Set<String> d = new HashSet<>();
		
		for(String s : sort.keySet()){
			String[] sp = s.split("\\.");
			StringBuilder sb = new StringBuilder();
			boolean has = false;
			
			for(int i = 0; i < sp.length; i++){
				if(sb.length() != 0) sb.append(".");
				sb.append(sp[i]);
				if(select.contains(sb.toString())){
					has = true;
					break;
				}
			}
			
			if(!has) d.add(s);
		}
		
		return d.isEmpty() ? null : d;
	}

	MongoBuilderValidator validator = new MongoBuilderValidator();

	@Override
	public Object traverse(ITraverse t) {
		validator = new MongoBuilderValidator();
		Object r = super.traverse(t);
		validator.validate();
		return r;
	}

	int limit = -1;
	public void setLimit(int limit) { this.limit = limit; }
	public int getLimit() {
		if(first) return 1;
		if(one) return 2;
		return limit;
	}

	int offset = -1;
	public void setOffset(int offset) { this.offset = offset; }
	public int getOffset() { 
		return offset; 
	}

    static String checkName(String nm){
        if(nm.startsWith("$")) throw new BuilderException("not field name "+nm);
        if(nm.contains("\n") || nm.contains("\r") || nm.contains("\t")) throw new RqlException("Not field name "+nm).errorCode("fieldError");
        return nm;
    }
}
