package com.gratex.rqlAntlr.mongo;

import com.fasterxml.jackson.databind.JavaType;
import com.gratex.rqlAntlr.model.*;
import com.gratex.rqlAntlr.mongo.conf.FieldInfo;
import com.gratex.rqlAntlr.mongo.conf.TypeInfo;
import com.gratex.rqlAntlr.mongo.conf.TypeInfoCache;
import com.gratex.rqlAntlr.mongo.spring.RqlMongoConfigurationSupport;
import com.gratex.rqlAntlr.spring.RqlWebMvcConfigurationSupport;
import gtx.generic.resolver.ReflectClass;
import jakarta.servlet.http.HttpServletRequest;
import org.bson.BSONObject;
import org.gtx.config.Config;
import org.gtx.config.Path;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.*;
import java.util.Map.Entry;

//import com.mongodb.LazyDBObject;

public class AbstractEvaluator {

	protected Class<?> root= null;
	public Class<?> root(){
		if(root != null) return root;
		return root(root).typeClass();
	}
	public void setRoot(Class<?> r){
		if(r != null) this.root = r;
	}

	private Config cnf = null;
	public void cnf(Config cnf) { this.cnf = cnf; }
	public Config cnf(){ return cnf; }

	private FilterHandler filterHnlr;

	protected FilterHandler getFilterHandler(){
		if(filterHnlr == null ) filterHnlr = RqlMongoConfigurationSupport.SUPPORT().getFilterHandler();
		return filterHnlr;
	}

	public AbstractEvaluator setFilterHandler(FilterHandler fh) {
		this.filterHnlr = fh;
		return this;
	}

	public AbstractEvaluator filter(Filter f){
		getFilterHandler().add(f);
		return this;
	}

	public TypeInfo root(Class<?> root){
//		return root != null ? TypeInfo.get(root) : (cnf == null ? null : cnf.getRoot());
		if(root != null){
			return TypeInfoCache.get(root);
		}else if(cnf != null){
			String s = (String)cnf.get("class");
			if(s != null) return TypeInfoCache.get(s);
		}
		return null;
	}

	public AbstractEvaluator(){
		//filterHandler = RqlMongoConfigurationSupport.SUPPORT().getFilterHandler();
	}

	protected boolean filter(String k, TypeInfo t){
		if(k.startsWith("_")){
			if(cnf != null){
				List<?> l = (List<?>)cnf.get(new Path(Collections.singletonList("include")));
                return l == null || !l.contains(k);
			}
			return true;
		}

		return false;
	}

	protected void resolveFilters(){
		if(cnf != null){
			Object f = cnf.get("_filters");
			if(f instanceof String){
				Filter fl = RqlMongoConfigurationSupport.SUPPORT().getFilter(f.toString());
				if(fl != null) filter(fl);
			}else if(f instanceof List l){
                for(Object tmp : l){
					Filter fl = RqlMongoConfigurationSupport.SUPPORT().getFilter(tmp.toString());
					if(fl != null) filter(fl);
				}
			}
		}
	}

	public Object filter(Object o, TypeInfo ti){
		if(ti != null) return filter(o, new Path(), ti );
		return filter(o, new Path(), (TypeInfo)null);
	}

	protected OutputMode objectMode = null;
	public AbstractEvaluator outputMode(OutputMode m){
		objectMode = m;
		return this;
	}

	protected FilterMode processMode(){
		return new FilterMode(true, this);
	}

	protected Object filter(Collection<Object> l, Path p, TypeInfo c){
		ArrayList<Object> al = new ArrayList<>(l.size());
		boolean q = false;
		for(Object x : l){
			Object r = filter(x, p, c);

			if(r != null) al.add(r);
			if(r != x) q = true;

			FilterHandler filterHandler = getFilterHandler();
			if(filterHandler != null && filterHandler.apply(c, al, cnf, p, al.size(), processMode())) q = true;
		}
		return q ? al : l;
	}

	protected Object filter(Object o, Path p, FieldInfo fi, List<ReflectClass> path){
		if(path != null && !path.isEmpty()){
			Class<?> c = path.get(0).raw();
			List<ReflectClass> pt = path.subList(1, path.size());

			if(Map.class.isAssignableFrom(c)){
				if(o instanceof Map){
					Map<Object, Object> l = (Map)o;
					Map ret = new LinkedHashMap();
					TypeInfo ti = fi.typeInfo();
					for(Map.Entry tmp : l.entrySet()){
						if(pt.isEmpty()){
							Object x = filter(tmp.getValue(), p, ti);
							if(x != null)ret.put(tmp.getKey(), x);
						}else{
							Object x = filter(tmp.getValue(), p, fi, pt);
							if(x != null)ret.put(tmp.getKey(), x);
						}
					}
					return ret;
				}/* else if(o instanceof LazyDBObject){
					LazyDBObject l = (LazyDBObject)o;
					Map ret = new LinkedHashMap();
					TypeInfo ti = fi.typeInfo();
					for(Map.Entry tmp : l.entrySet()){
						if(pt.isEmpty()){
							Object x = filter(tmp.getValue(), p, ti);
							if(x != null)ret.put(tmp.getKey(), x);
						}else{
							Object x = filter(tmp.getValue(), p, fi, pt);
							if(x != null) ret.put(tmp.getKey(), x);
						}
					}
					return ret;
				} */
			}else if(Collection.class.isAssignableFrom(c)){
				if(o instanceof Collection l){
                    List ret = new ArrayList(l.size());

					boolean q = false;
					TypeInfo ti = fi.typeInfo();
					for(Object tmp : l){
						if(pt.isEmpty()){
							Object x = filter(tmp, p, ti);
							if(x != null)ret.add(x);
                            if(x != tmp) q = true;
						}else{
							Object x = filter(tmp, p, fi, pt);
                            if(x != null)ret.add(x);
                            if(x != tmp) q = true;
						}
					}
					return q ? ret : l;
				}
			}
		}

		if(fi == null) return filter(o, p, (TypeInfo)null);
		return filter(o, p, fi.typeInfo());
	}

	protected Object filter(Object o, Path p, FieldInfo fi){
		return filter(o, p, fi, fi == null ? null : fi.path());
	}

	private List<Path> ifSelect = null;

	private List<?> getExclude(Path p){
		if(cnf == null) return null;

		if(ifSelect == null){
			ifSelect = new ArrayList<>();

			if(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes sra){
                HttpServletRequest req = sra.getRequest();

				HashMap<String, Object> m = cnf.function("ifSelect");
				if(m != null){
					ITraverse t = req == null ? null : RqlWebMvcConfigurationSupport.SUPPORT().getRqlArgumentResolver().resolve(req);

					final ArrayList<Path> sel = new ArrayList<>();

					if(t != null) {
						new Perdicate(true) {
							@Override
							protected boolean doAccept() {
								return forType("select") || forType("xSelect");
							}

							public boolean accept(ITraverse t){
								boolean a = super.accept(t);
								if(a){
									ICallOperator op = (ICallOperator)t;
									for(IArgument arg : op.getArguments()){
										ITypedValue v = (ITypedValue)arg;
										String p = v.getValue( null );
										sel.add(new Path(Arrays.asList(p.split("\\."))));
									}
								}
								return a;
							}

						}.filter(t);
					}

					for(Map.Entry<String, Object> v : m.entrySet()){

						if(RqlMongoConfigurationSupport.SUPPORT().hasToken(v.getKey())){
							Object l = v.getValue();
							if(l instanceof List){
								for(Object tmp : (List)l){
									Path px = new Path(Arrays.asList(tmp.toString().split("\\.")));
									if(!sel.contains(px)) ifSelect.add(px);
								}
							}else{
								Path px = new Path(Arrays.asList(l.toString().split("\\.")));
								if(!sel.contains(px)) ifSelect.add(px);
							}
						}else {
							Object l = v.getValue();
							if(l instanceof List){
								for(Object tmp : (List)l){
									Path px = new Path(Arrays.asList(tmp.toString().split("\\.")));
									ifSelect.add(px);
								}
							}else{
								Path px = new Path(Arrays.asList(l.toString().split("\\.")));
								ifSelect.add(px);
							}
						}
					}
				}

			}
		}

		List<Object> l = new ArrayList<>();
		for(Path s : ifSelect) {
			if(s.elements().subList(0, s.elements().size() - 1).equals(p.elements())){
				l.add(s.elements().get(s.elements().size() - 1));
			}
		}

		List<?> lg = (List<?>)cnf.get(new Path(Collections.singletonList("exclude")));
		if(lg != null){
			if(l == null) l = new ArrayList<>(lg.size());
			l.addAll(lg);
		}

		List<?> ll = (List<?>)cnf.get(p.add("exclude"));
		if(ll != null){
			if(l == null) l = new ArrayList<>(ll.size());
			l.addAll(ll);
		}

		return l;
	}

	protected Object filter(Map<Object, Object> m, Path p, TypeInfo c){
//		if("transitionDates".equals(p.toString())){
//			System.out.println();
//		}

//		TypeInfo n = TypeInfo.get((String)m.get("_class"), c, (String)m.get("_type"));
		TypeInfo local = TypeInfoCache.get((String)m.get("_class"), c, (String)m.get(c != null ? c.getTpeProp() : "_type")); // TypeInfo local = n != null ? n : c;

		Map<String, Object> mm = new LinkedHashMap<>();

		boolean q = false;

		for(Entry<Object, Object> v : m.entrySet()){
			if(v.getKey() instanceof String && filter(v.getKey().toString(), c) ){
				q = true;
				continue;
			}

			Object tmp = v.getValue();

			Path pt = /*p == null ? null :*/ p.add(v.getKey().toString()); // new Path(, p);
			Object vv = filter(tmp, pt, local == null ? null : getType(local, pt, v.getKey().toString()) );

			if(vv != null) mm.put(v.getKey().toString(), vv);
			if(tmp != vv) q = true;

			FilterHandler filterHandler = getFilterHandler();
			if(filterHandler != null && filterHandler.apply(local, mm, cnf, pt, v.getKey().toString(), processMode())) q = true;
		}

		if(cnf != null){
			List<?> l = getExclude(p);
            if(l != null && !l.isEmpty()){
                for(Object k : l) mm.remove(k);
                q = true;
            }
		}

		return q ? mm : m;
	}

	protected FieldInfo getType(TypeInfo local, Path p, String k){
		FieldInfo f = local.property(k);
		if(f != null) return f;
		JavaType jt = root == null ? null : RqlMongoConfigurationSupport.SUPPORT().getPropertyType(root, p.toString());
		if(jt != null) return new FieldInfo(TypeInfoCache.get(jt.getRawClass()), null, null);
		return null;
	}

	public Object filter(Object o, Path p, TypeInfo c){
//		if("transitionDates".equals(p.toString())){
//			System.out.println();
//		}
		//o = c.filter(o);

//		if(p.toString().endsWith(".layerMDP")){
//			System.out.println();
//		}

		FilterHandler filterHandler = getFilterHandler();
		if(filterHandler != null) o = filterHandler.apply(p, c, o, processMode());

		// resolve enums

		if(o instanceof BSONObject bo){
            if(bo instanceof List){
				@SuppressWarnings("unchecked")
				List<Object> l = (List<Object>)bo;
				return filter(l, p, c);
			}else if(bo instanceof Map){
				@SuppressWarnings("unchecked")
				Map<Object, Object> m = (Map<Object, Object>)bo;
				return filter(m, p, c);
			}else{
//				if(bo instanceof LazyDBObject){
//					Map<String, Object> m = new LinkedHashMap<>();
//
////					TypeInfo n = TypeInfo.get((String)bo.get("_class"), c, (String)m.get("_type"));
//					TypeInfo local = TypeInfoCache.get((String)bo.get("_class"), c, (String)bo.get( c != null ? c.getTpeProp() : "_type")); //  n != null ? n : c;
//
//					for(String k : bo.keySet()){
//						if( filter(k, local) ) continue;
//
//						Object tmp = bo.get(k);
//
//						Path pt = /*p == null ? null :*/ p.add(k); // new Path(k, p);
//						Object v = filter(tmp, pt, local == null ? null : getType(local, pt, k));
//
//						if(v != null) m.put(k, v);
//
//						if(filterHandler != null) filterHandler.apply(local, m, cnf, pt, k, processMode());
//
//					}
//
//					if(cnf != null){
//						List<?> l = getExclude(p);
//                        if(l != null && !l.isEmpty()){
//                            for(Object k : l) m.remove(k);
//                        }
//					}
//
//					return m;
//				}else{
//					TypeInfo n = TypeInfo.get((String)bo.removeField("_class"), c, (String)bo.removeField("_type"));
					TypeInfo local = TypeInfoCache.get((String)bo.removeField("_class"), c, (String)bo.removeField(c != null ? c.getTpeProp() : "_type")); // n != null ? n : c;


				  Set<String> var = bo.keySet();
				  for(String k : var.toArray(new String[var.size()])){
						if( filter(k, local) ){
							bo.removeField(k);
							continue;
						}

						Object tmp = bo.get(k);
			  			Path pt = p.add(k);
						Object vv = filter(tmp, /* cnf == null ? null : */ pt /*new Path(k, p)*/ , local == null ? null : getType(local, pt,k));
						if(vv != tmp){
							if(vv == null) bo.removeField(k);
							else bo.put(k, vv);
						}
					}
				// }
			}
		}else if(o instanceof Collection){
			@SuppressWarnings("unchecked")
			Collection<Object> l = (Collection<Object>)o;
			return filter(l, p, c);
		}else if(o instanceof Map){
			@SuppressWarnings("unchecked")
			Map<Object, Object> m = (Map<Object, Object>)o;
			return filter(m, p, c);
		}

		return o;
	}

	protected Object debug(Object o){
		if(o instanceof BSONObject bo){
            if(bo instanceof List){
				List l = new ArrayList<>();
				for(Object x : (List)bo) l.add( debug(x) );
				return l;
			}else if(bo instanceof Map){
				Map<String, Object> m = new LinkedHashMap<>();
				for(Map.Entry<String, Object> e : ((Map<String, Object>)bo).entrySet()){
					m.put(e.getKey(), debug(e.getValue()));
				}
				return m;
			}/*else{
				if(bo instanceof LazyDBObject){
					Map<String, Object> m = new LinkedHashMap<>();
					for(String k : bo.keySet()){
						m.put(k, debug( bo.get(k)));
					}
					return m;
				}else{
					return bo;
				}
			}*/
		}
		return o;
	}

	final Map<Class<?>, Map<Object, Object>> joinCache = new HashMap<>();

	public Map<Object, Object> getJoinCache(Class<?> j){
		return joinCache.get(j);
	}

	public void addJoinCache(Class<?> j, Map<Object, Object> v){
		Map<Object, Object> m = joinCache.get(j);
		if(m != null) m.putAll(v);
		else joinCache.put(j, v);
	}

}
