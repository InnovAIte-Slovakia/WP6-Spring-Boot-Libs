package com.gratex.rqlAntlr.mongo;

import com.gratex.rqlAntlr.RqlException;
import com.gratex.rqlAntlr.conf.ConfUtils;
import com.gratex.rqlAntlr.conf.IRequest;
import com.gratex.rqlAntlr.conf.IRequestTraverse;
import com.gratex.rqlAntlr.match.MtNode;
import com.gratex.rqlAntlr.match.RqlMatcher;
import com.gratex.rqlAntlr.model.*;
import com.gratex.rqlAntlr.mongo.conf.FieldInfo;
import com.gratex.rqlAntlr.mongo.conf.TypeInfo;
import com.gratex.rqlAntlr.mongo.conf.TypeInfoCache;
import com.gratex.rqlAntlr.mongo.func.AgregateFunc;
import com.gratex.rqlAntlr.mongo.spring.RqlMongoConfigurationSupport;
import com.gratex.rqlAntlr.spring.RqlWebMvcConfigurationSupport;
import com.gratex.rqlAntlr.xpath.IDateHandler;
import com.gratex.rqlAntlr.xpath.XApply;
import com.gratex.rqlAntlr.xpath.XSelect;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.bson.Document;
import org.gtx.config.Config;
import org.gtx.config.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public class MongoEvaluator extends AbstractEvaluator{
	Logger log = LoggerFactory.getLogger(MongoEvaluator.class);

	public enum Mode{
		GET_MODE("get"), SEARCH_MODE("search");
		
		private final String value;
		Mode(final String value) { this.value = value; }
		public String  value(){ return value; }
		
	}
//	private static final String GET_MODE = "get";
//	private static final String SEARCH_MODE = "search";

	protected Mode mode = Mode.GET_MODE;
	public Mode mode() { return mode; }

	private final IMongoCollection con;

	protected String url = null;
	protected Map<String, String> parms = null;

	public MongoEvaluator setUrl(final String url) {
		this.url = url;
		return this;
	}

	protected String[] filter = null;
	public MongoEvaluator setFilter(final String... filter) {
		this.filter = filter;
		return this;
	}

	@Override
	public MongoEvaluator setFilterHandler(final FilterHandler fh) {
		super.setFilterHandler(fh);
		return this;
	}
	
	public MongoEvaluator setParms(final Map<String, String> parms) {
		this.parms = parms;
		return this;
	}

	public MongoEvaluator(final IMongoCollection con, final String confName, final Class<?> r) {
		this(con, confName == null ? null : RqlMongoConfigurationSupport.SUPPORT().getConfigLoader().load(confName), r);
	}

//	public MongoEvaluator(IMongoCollection con, String confName) {
//		this(con, RqlMongoConfigurationSupport.SUPPORT().getConfigLoader().load(confName), null);
//	}
//
//	public MongoEvaluator(IMongoCollection con) {
//		this(con, (Config)null, null);
//	}

	public MongoEvaluator(final IMongoCollection con, final Config cnf, final Class<?> root) {
		cnf(cnf);
		this.root = root;
		this.con = con;
	}


	public MongoEvaluator modeSearch() {
		mode = Mode.SEARCH_MODE;
		return this;
	}

	public MongoEvaluator modeGet(){
		mode = Mode.GET_MODE;
		return this;

	}
	
	@Override
	public MongoEvaluator outputMode(final OutputMode m) {
		super.outputMode(m);
		return this;
	}

	@Override
	protected FilterMode processMode() {		
		return new FilterMode(false, this);
	}

	public Object eval(final String rql){
		return eval(rql, null, null);
	}

    String[] filterLookup(ITraverse t){
        if(t == null) return null;
        List<ITraverse> tf = t.lookup(new Perdicate() {
            @Override
            protected boolean doAccept() {
                return forType(Type.filter);
            }
        });
        if(tf != null){
            ArrayList<String> l = new ArrayList<>();
            for(ITraverse x : tf){
                ICallOperator c = (ICallOperator)x;
                for(IArgument a : c.getArguments()) l.add(((ITypedValue)a).getValue( null ));
            }
            if(!l.isEmpty()) return l.toArray(new String[l.size()]);
        }
        return null;
    }

	public Object eval(String rql, final HttpServletRequest req, final HttpServletResponse response){
		if(cnf() != null){
            if(url != null){
				Object o = cnf().get(new Path(Arrays.asList(mode.value(), url)));
				if(o != null){
					String q = o.toString();
					if(parms != null) {
						for(Map.Entry<String, String> e : parms.entrySet()) {
							q = q.replace("{"+e.getKey()+"}", e.getValue());
						}
					}
					if(!q.isEmpty()){
						if(rql == null || rql.isEmpty()) {
							rql = q;
						} else {
							rql = "("+rql+")&("+q+")";
						}
					}
				}
			}

            String[] filter = this.filter;
            if(filter == null && rql != null && !rql.isEmpty()) filter = filterLookup(RqlWebMvcConfigurationSupport.SUPPORT().getRqlArgumentResolver().resolve(rql));

			if(filter != null){
				Object o = cnf().get("filter");
				if(o instanceof Map m){
                    for(String f : filter){
						String q = (String)m.get(f);
						if(q != null){
							if(rql == null || rql.isEmpty()) {
								rql = q;
							} else {
								rql = "("+rql+")&("+q+")";
							}
						}
					}
				}
			}
		}
		ITraverse t = rql == null || rql.isEmpty() ? null : RqlWebMvcConfigurationSupport.SUPPORT().getRqlArgumentResolver().resolve(rql);
		return eval(t, req, response);
	}

	protected ITraverse filter(final ITraverse t){
		return t;
	}
	
	private void check(final Object m, final ITraverse t, final IRequest r){		
		if(m instanceof ResolvedList rl){

            ITraverse nt = t == null ? null : filter(t);
			
			boolean ok = false;
			for(MtNode n : rl.getObjects()){
				if(n.match(nt)){
					ok = true;
					break;
				}
			}
			if(!ok){
				if(r == null) {
					throw new RqlException("no match found");
				} else{
					String url = r.getHttpServletRequest() == null ? "" : r.getHttpServletRequest().getRequestURI() + "?" + r.getHttpServletRequest().getQueryString();
					throw new RqlException("no match found in "+url);
				}
			}
		}	
	}
	
	public Object eval(final IRequest rql){
        if(rql.getLimOverride() != -1) {
			setLimOverride(rql.getLimOverride());
		}
        if(rql.getOffsetOverride() != -1) {
			setOffsetOverride(rql.getOffsetOverride());
		}

		if(cnf() != null){
			Object m = null;

			if(url != null) {
				m = cnf().get(new Path(Arrays.asList("match",url)));
			}
			if(m == null) {
				m = cnf().get("match");
			}

            String[] filter = this.filter;
            if(filter == null && rql != null) filter = filterLookup(rql.getTraverse());

			if(m instanceof List<?> l){
                ArrayList<MtNode> ml = new ArrayList<>();
				for(Object o : l) {
					ml.add(new RqlMatcher(o.toString()).build());
				}
				m = new ResolvedList(ml);
				cnf().put(new Path(Collections.singletonList("match")), m);
			}

			if(url != null){
				Object o = cnf().get(mode.value()+"."+url);
				if(o != null){
					String q = o.toString();
					if(parms != null) {
						for(Map.Entry<String, String> e : parms.entrySet()) {
							q = q.replace("{"+e.getKey()+"}", e.getValue());
						}
					}
					if(!q.isEmpty()){
						String qs = rql.getHttpServletRequest().getQueryString();

						if(qs == null || qs.isEmpty()) {
							qs = q;
						}
						else {
							qs = ConfUtils.rqlTemplate(q, qs); //"(" + qs + ")&(" + q + ")";
						}

						if(filter != null){
							Object oo = cnf().get("filter");
							if(oo instanceof Map mm){
                                for(String f : filter){
									String qq = (String)mm.get(f);
									if(qq != null){
										if(qs.isEmpty()) {
											qs = qq;
										} else {
											qs = "("+qs+")&("+qq+")";
										}
									}
								}
							}
						}
						
						ITraverse t = RqlWebMvcConfigurationSupport.SUPPORT().getRqlArgumentResolver().resolve(qs);						
						check(m, t, rql);
						
						IRequestTraverse rt = rql.requestTraverse();
						if(rt != null) {
							t = rt.apply(t);
						}
						return eval(t, rql.getHttpServletRequest(), rql.getHttpServletResponse());
					}
				}
			}
			
			if(filter != null){
				Object oo = cnf().get("filter");
				if(oo instanceof Map mm){

                    String qs = rql.getHttpServletRequest().getQueryString();
					
					for(String f : filter){
						String qq = (String)mm.get(f);
						if(qq != null){
							
							if(qs == null || qs.isEmpty()) {
								qs = qq;
							}
							else {
								qs = ConfUtils.rqlTemplate(qq, qs); //"("+qs+")&("+qq+")";
							}
						}
					}
					
					ITraverse t = RqlWebMvcConfigurationSupport.SUPPORT().getRqlArgumentResolver().resolve(qs);
					check(m, t, rql);
					
					IRequestTraverse rt = rql.requestTraverse();
					if(rt != null) {
						t = rt.apply(t);
					}
					return eval(t, rql.getHttpServletRequest(), rql.getHttpServletResponse());
				}
			}	
			
			check(m, rql.getTraverse(), rql);				
		}
		
		return eval(rql.getTraverse(), rql.getHttpServletRequest(), rql.getHttpServletResponse());
	}

	public Object eval(final ITraverse rql){
		return eval(rql, null, null);
	}

	private Set<String> dontSelect = null;

	@Override
	public Object filter(final Object o, final TypeInfo ti){
		if(dontSelect != null) {
			return filter(o, new Path(), ti );
		}
		return super.filter(o, ti);
	}

	@Override
	public Object filter(final Object o, final Path p, final TypeInfo c){
		if(dontSelect != null && dontSelect.contains(p.toString())) {
			return null;
		}
		return super.filter(o, p, c);
	}
	
	private IDateHandler dh = null;
	public MongoEvaluator dateHandler(final IDateHandler h){
		this.dh = h;
		return this;
	}
	
	protected MongoBuilder createMongoBuilder(final TypeInfo i, final FilterHandler fh){
		return RqlMongoConfigurationSupport.SUPPORT().createMongoBuilder(i, fh, dh);
	}
	
//	private static final Logger log = Logger.getLogger(MongoEvaluator.class);
	
	protected Document customQuery(final Document q){
		return q;
	}

	private Integer limOverride = null;
	private Integer offsetOverride = null;
	
	public MongoEvaluator setLimOverride(final Integer limOverride) {
		this.limOverride = limOverride;
		return this;
	}

	public MongoEvaluator setOffsetOverride(final Integer offsetOverride) {
		this.offsetOverride = offsetOverride;
		return this;
	}

	boolean noEval = false;
	public MongoEvaluator noEvalMode(){
		noEval = true;
		return this;
	}
	
	public Object eval(final ITraverse rql, final HttpServletRequest req, final HttpServletResponse response){
		if(req != null){
			req.setAttribute(IRequest.PROCESED, true);
		}
		
		resolveFilters();
		
		//TODO count
		Long cnt = null;
		boolean count = ConfUtils.count(req); // == null ? RqlMongoConfigurationSupport.SUPPORT().count() : Boolean.parseBoolean(req.getHeader("count"));
		
		boolean debug = req != null && "true".equals(req.getHeader("debug"));
		Map<String, Object> debugMap = debug ? new LinkedHashMap<String, Object>() : null;

		TypeInfo ti = root(root);

		if(debug && ti != null) {
			debugMap.put("class", ti.typeClass() == null ? "" : ti.typeClass().getName());
		}

		MongoBuilder b = createMongoBuilder(ti, getFilterHandler());

		Document q = rql == null ? null : (Document)b.traverse(rql);
		q = customQuery(q);
		
		if(q != null){
			if(debug) {
				debugMap.put("query", q);
			}
		}

		if(b.isCount()) {
			return q == null ? con.count(new Document()) : con.count(q);
		}
		
		if(count) {
			cnt = (Long)con.count(q);
		}
		
//		DBCursor c; // = con.find(q, b.getSelect());

		if(req != null){
			String r = req.getHeader("Range");
			if(r == null){
				Object tmp = req.getAttribute("Range");
				if(tmp instanceof String) {
					r = (String)tmp;
				}
			}
			
			if(r != null){
        String[] tmpss = r.split("=");
        if(tmpss.length != 2) {
			throw new RqlException("Invalid range").errorCode("pagingError");
		}

        String ss = tmpss[1];
				if(debug) {
					debugMap.put("range", ss);
				}					
				
				String[] rr = ss.split("-");
				int off = 0;
				if(b.getOffset() == -1){
					try { off = Integer.parseInt(rr[0]);
          }catch (NumberFormatException exc){ throw new RqlException("Invalid range", exc).errorCode("pagingError"); }
					b.setOffset(off);
				}
				if(b.getLimit() == -1 && rr.length > 1 ){
          try{
					  int tmp = Integer.parseInt(rr[1]);
					  if(tmp < off) {
						throw new RqlException("Invalid range").errorCode("pagingError");
					}
					  b.setLimit(1+tmp-off);
          }catch (NumberFormatException exc){ throw new RqlException("Invalid range", exc).errorCode("pagingError"); }
				}
			}
		}

//		Class<?> dmr = ti == null ? null : ti.typeClass();
		int off = b.getOffset(); // -1 none 
		int lim = b.getLimit(); // -1 none

		if(debug){
			debugMap.put("getOffset", off);
			debugMap.put("getLimit", lim);
		}
		
		if(offsetOverride != null ) {
			off = offsetOverride;
		}
		
		if(limOverride != null ) {
			lim = limOverride;
		} else{
			if(mode == Mode.SEARCH_MODE){
				// user value

				if ( lim <= 0){
					Object oLim = null;
					if(url != null && cnf() != null){
						oLim = cnf().get(new Path(Arrays.asList(mode.value(), url, "limit")));
					}
					
					if ( oLim == null) {
						lim = RqlMongoConfigurationSupport.SUPPORT().limit();
					} else {
						lim = Integer.parseInt(oLim.toString());
					}
				}
			}
			
			int maxLim = RqlMongoConfigurationSupport.SUPPORT().maxLimit();
			
			if ( lim > maxLim || lim == -1 ){
				if(response != null) {
					response.setHeader("Response-limited", ""+maxLim);
				}
				lim = maxLim;	
			}
		}
		
		if(debug){
			debugMap.put("setOffset", off);
			debugMap.put("setLimit", lim);
		}
		
		XApply a = b.getApply();

		boolean xOpt = true;
		if(a != null) xOpt = a.asSelect() != null;

	    if(!count || xOpt){
	        if (lim != -1) {
				if(lim == 0) {
					con.limit(RqlMongoConfigurationSupport.SUPPORT().limit());
				}else {
				con.limit(lim);
			}
			}
            if (off != -1) {
				con.skip(off);
			}
        }

		Map srt = b.getSort();
		if(srt != null && !srt.isEmpty()) {
			con.sort(srt);
		}

		Iterator<Document> i;

		if(noEval) {
			con.limit(-2);
		}
				
		if(rql == null) {
			i = con.find(q, null, null);
		} else {
            List<Lookup> l = b.getLookup();
            if(l != null && cnf() != null){
                for(Lookup t: l){
                	String lNm = t.getName();
                    Map m = (Map)cnf().get(lNm);
                    if(m == null || !m.containsKey("join") || !m.containsKey("id")) {
                    	Class rt = root();
                    	if(rt == null) {
                    		throw new RuntimeException("undefined join for "+lNm);
                    	}
                    	Class<?> cls = TypeInfoCache.get(rt).propertyTypeInfo(lNm).typeClass();
	                    t.set("#", cls.getName());
                    }else {
                    String jn = m.get("join").toString();
                    String id = m.get("id").toString();
                    t.set(jn, id);
                }
                }
            }else {
                l = null;
            }
			i = con.find(q, b.getSelect(), l);
		}

		if(noEval){
			i.hasNext();
			return i.next();
		}
		
//		 = c.iterator();

		List dbRes = null;
		if(debug){
			dbRes = new ArrayList();
			debugMap.put("result", dbRes);
		}

		dontSelect = b.getSortSelectDif();

		XSelect xsel = null;
		if(RqlMongoConfigurationSupport.SUPPORT().jdbc()){
			List<String> sf = b.getSelectFields();
			if(sf != null && !sf.isEmpty()){
				List<String> xsf = new ArrayList<String>(sf.size());
				for(String s : sf) {
					xsf.add(s.replace(".", "/"));
				}
				xsel = (new XSelect(xsf)).nodeMode();
			}
		}
		
		
		List<Object> out = new ArrayList<>();
		while(i.hasNext()){
			Object o = i.next();

			if(debug) {
				dbRes.add(debug(o));
			}

            if(xsel != null) {
				o = xsel.apply(o);
			}
			Object res = filter(o, ti);
			
			if(res != null)
			 {
				out.add(res);
//				if(a == null) out.add(res);
//				else{
//					Object t = a.apply(res);
//					if(t != null) out.add(t);
//				}
			}
			
			for(AgregateFunc f : b.getAggregates()) {
				f.eval((Map)o);
			}
		}

		if(i instanceof AutoCloseable){
			try {
				((AutoCloseable)i).close();
			}catch (Exception exc){
				log.error(exc.getMessage(), exc);
			}
		}

        List<Object> outPost = (List)getFilterHandler().post(out);

        if(a == null) {
			out = outPost;
		} else{
            out = new ArrayList<>(outPost.size());
            for(Object res : outPost) {
                Object t = a.apply(res);
                if (t != null) {
					out.add(t);
				}
            }
        }

		boolean first = b.isFirst();
		boolean one = b.isOne();
		
		String totalCount = null;
		if(!xOpt){
			first = first || a.isFirst();
			one = one || a.isOne();
			
			out = a.applyAll(out);
			
			if(count){
				totalCount = Integer.toString(out.size());
				
				if(off >= 0 && lim >= 0){
					if(off > out.size()) {
						out = Collections.emptyList();
					}
					out = out.subList(off, Math.min(off+lim, out.size()));					
				}else if(off >= 0){
					if(off > out.size()) {
						out = Collections.emptyList();
					}
					out = out.subList(off, out.size());					
				}else if(lim >= 0){
					out = out.subList(0, Math.min(lim, out.size()));
				}
			}
		}
		
		Object ret = out;

		if(first){
			if(one && out.size() != 1) {
				throw new RqlException("The query's result set has more or less than one record in it").errorCode("resultError");
			}
			if(out.isEmpty()) {
				return null;
			}
			ret = out.get(0);		
		}
		
		if(response != null){
			//int off = b.getOffset();
			if(off < 0) {
				off = 0;
			}

			//int lim = b.getLimit();
			if(lim < 0) {
				lim = 0;
			}
			lim = ret instanceof Collection ? ((Collection<?>)ret).size() : 1 ; //out.size();
			
			if(count){
				if(totalCount == null) {
					totalCount = cnt.toString();
				}
			} else {
				totalCount = out.isEmpty() && off == 0 ? "0" : "*";
			}

			response.setHeader("Content-Range", "items "+off+"-"+Math.max(off,lim+off-1)+"/"+totalCount);
		}

		// ak je response null a typ je list treba posielat []
		if(ret == null && a != null && ti != null){
			XSelect sel = a.asSelect();
			if(sel != null){
				FieldInfo selInfo =  ti.path(sel.getXpath());
				if(selInfo != null && List.class.isAssignableFrom(selInfo.rawClass())){
					return Collections.emptyList();
				}
			}
		}

		if(debug){
			debugMap.put("return", ret);
		}

		return debug ? debugMap : ret;
	}

	@Override
	public MongoEvaluator filter(final Filter f) {
		super.filter(f);
		return this;
	}
	
}
