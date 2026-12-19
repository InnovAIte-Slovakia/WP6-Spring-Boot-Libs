package com.gratex.rqlAntlr.conf;

import com.gratex.rqlAntlr.RqlException;
import com.gratex.rqlAntlr.model.IOpType;
import com.gratex.rqlAntlr.model.ITraverse;
import com.gratex.rqlAntlr.model.ValueType;
import com.gratex.rqlAntlr.model.builder.IRqlContext;
import com.gratex.rqlAntlr.model.builder.ListRqlBuilder;
import com.gratex.rqlAntlr.mongo.ObjectEvaluator;
import com.gratex.rqlAntlr.mongo.spring.RqlMongoConfigurationSupport;
import com.gratex.rqlAntlr.spring.RqlWebMvcConfigurationSupport;
import com.gratex.rqlAntlr.xpath.XEvalBuilder;
import com.gratex.rqlAntlr.xpath.XSelect;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.gtx.config.Config;
import org.gtx.config.Path;
import org.springframework.http.HttpMessage;

import java.util.*;

public class Request implements IRequest {

	private static final String GET_MODE = "get";

	private final HttpServletRequest request;
	private final HttpServletResponse response;
	private final HttpMessage message;

	public Request(HttpServletRequest request, HttpServletResponse response) {
		this.request = request;
		this.response = response;
		message = null;
	}

	public Request(HttpServletRequest request, HttpMessage message) {
		this.request = request;
		this.message = message;
		response = null;
	}

	@Override
	public ITraverse getTraverse() {
		ITraverse t = request == null ? null
				: RqlWebMvcConfigurationSupport.SUPPORT().getRqlArgumentResolver().resolve(request);
		if (rt != null) {
			if (ct != null)
				return ct;
			return ct = rt.apply(t);
		}
		return t;
	}

	private ITraverse ct = null;

	private IRequestTraverse rt = null;

	@Override
	public IRequestTraverse requestTraverse() {
		return rt;
	}

	@Override
	public IRequest with(IRequestTraverse t) {
		rt = t;
		return this;
	}

	@Override
	public HttpServletRequest getHttpServletRequest() {
		return request;
	}

	@Override
	public HttpServletResponse getHttpServletResponse() {
		return response;
	}

	// -----------------------------------------------------------------------------------

	int offsetOverride = -1;
	int limOverride = -1;

	@Override
	public int getLimOverride() {
		return limOverride;
	}

	@Override
	public int getOffsetOverride() {
		return offsetOverride;
	}

	@Override
	public IRequest setOffsetOverride(int offset) {
		offsetOverride = offset;
		return this;
	}

	@Override
	public IRequest setLimOverride(int limit) {
		limOverride = limit;
		return this;
	}

	// -----------------------------------------------------------------------------------

	private int off = -2;
	private int lim = -2;

	void offLim() {
		String r = request.getHeader("Range");
		if (r == null) {
			Object tmp = request.getAttribute("Range");
			if (tmp instanceof String)
				r = (String) tmp;
		}

		if (r != null) {
			String[] tmprr = r.split("=");
			if (tmprr.length != 2)
				throw new RqlException("Invalid range").errorCode("pagingError");

			String[] rr = tmprr[1].split("-");
			try {
				off = Integer.parseInt(rr[0]);
			} catch (NumberFormatException exc) {
				throw new RqlException("Invalid range", exc).errorCode("pagingError");
			}
			if (rr.length == 2) {
				try {
					int tmp = Integer.parseInt(rr[1]);
					if (tmp < off)
						throw new RqlException("Invalid range").errorCode("pagingError");
					lim = 1 + tmp - off;
				} catch (NumberFormatException exc) {
					throw new RqlException("Invalid range", exc).errorCode("pagingError");
				}
			} else
				lim = -1;
		} else {
			off = lim = -1;
		}
	}

	@Override
	public IRequest setOffset(int offset) {
		this.off = offset;
		return this;
	}

	@Override
	public IRequest setLimit(int limit) {
		this.lim = limit;
		return this;
	}

	@Override
	public int getOffset() {
		if (off == -2)
			offLim();
		return off;
	}

	@Override
	public int getLimit() {
		if (lim == -2)
			offLim();
		return lim;
	}

	@Override
	public <T extends Collection<?>> T setContentRange(T col) {
		setContentRange(col.size());
		return col;
	}

	@Override
	public IRequest setContentRange(long limit) {
		int of = getOffset();
		if (of < 0)
			of = 0;
		setContentRange(of, limit);
		return this;
	}

	@Override
	public IRequest setContentRange(long off, long lim) {
		return setContentRange(off, lim, -1);
	}

	@Override
	public <T extends Collection<?>> T setContentRange(T c, long size) {
		int of = getOffset();
		if (of < 0)
			of = 0;
		setContentRange(of, c.size(), size);
		return c;
	}

	@Override
	public IRequest setContentRange(long off, long lim, long size) {
		String c = size != -1 ? Long.toString(size) : (lim == 0 && off == 0 ? "0" : "*");
		String itms = "items " + off + "-" + Math.max(off, off + lim - 1) + "/" + c;
		if (this.response != null)
			response.setHeader("Content-Range", itms);
		if (message != null)
			message.getHeaders().set("Content-Range", itms);
		return this;
	}

	private boolean ur = true;

	@Override
	public void userRange() {
		ur = false;
		if (request != null) {
			request.setAttribute("com.gratex.rqlAntlr.conf.IRequest.user_range", true);
		}
	}

	@Override
	public Object apply(Object o) {
		if (o instanceof List<?> l) {
			boolean pg = ur;
			if (pg && request != null) {
				Boolean urb = (Boolean) request.getAttribute("com.gratex.rqlAntlr.conf.IRequest.user_range");
				if (urb != null && urb)
					pg = false;
			}

            if (!pg)
				return setContentRange(l);

			boolean count = ConfUtils.count(request); // == null ?
														// RqlMongoConfigurationSupport.SUPPORT().count()
														// :
														// Boolean.parseBoolean(request.getHeader("count"));

			int of = getOffset();
			int lm = getLimit();

			long cnt = count ? l.size() : -1;

			if (of >= 0 && lm >= 0) {
				if (of > l.size())
					return setContentRange(Collections.emptyList());
				l = l.subList(of, Math.min(of + lm, l.size()));
				setContentRange(l, cnt);
				return l;
			} else if (of >= 0) {
				if (of > l.size())
					return setContentRange(Collections.emptyList());
				l = l.subList(of, l.size());
				setContentRange(l, cnt);
				return l;
			} else if (lm >= 0) {
				l = l.subList(0, Math.min(lm, l.size()));
				setContentRange(0, l.size(), cnt);
				return l;
			} else {
				setContentRange(0, l.size(), cnt);
				return l;
			}

		} else if (o instanceof Collection)
			return setContentRange((Collection) o);

		return o;
	}

	private IRequestBuilder rb = null;

	@Override
	public IRequest with(IRequestBuilder t) {
		this.rb = t;
		return this;
	}

	protected Object apply(ITraverse rql, Object o) {
		if (rql == null)
			return apply(o);

		Object tmp = (rb != null ? rb.create() : new XEvalBuilder()).apply(rql, o);
		return apply(tmp);
	}

	Object traverse(Config c, Class<?> rc, Object o) {
		o = RqlWebMvcConfigurationSupport.SUPPORT().rqlSerialize(o);
		ObjectEvaluator ev = RqlMongoConfigurationSupport.SUPPORT().objectEvaluator(c);
		ev.setRoot(rc);

		return ev.filter(o);
	}

	public Object xApply(String confName, Object o, Class<?> tpe){
		if (o == null) return null;

		Class<?> rc = resolveClass(o);

		Config c = confName == null ? RqlMongoConfigurationSupport.SUPPORT().getConfigLoader().load(rc)
				: RqlMongoConfigurationSupport.SUPPORT().getConfigLoader().load(confName);

		return xApply(c, o, tpe);
	}

    @Override
    public Object xApply(String confName, Object o) {
        if (o == null) return null;

        Class<?> rc = resolveClass(o);

        Config c = confName == null ? RqlMongoConfigurationSupport.SUPPORT().getConfigLoader().load(rc)
                : RqlMongoConfigurationSupport.SUPPORT().getConfigLoader().load(confName);

        return xApply(c, o);
    }

	public Object xApply(Config conf, Object o, Class<?> tpe){
		if (o == null) return null;

		if (request != null) {
			Boolean b = (Boolean) request.getAttribute(IRequest.PROCESED);
			if (b != null && b)
				return o;
			request.setAttribute(IRequest.PROCESED, true);
		}

		o = traverse(conf, tpe, o);

		return apply(getTraverse(), o);
	}

    @Override
    public Object xApply(Config c, Object o) {
        if (o == null) return null;

		if (request != null) {
			Boolean b = (Boolean) request.getAttribute(IRequest.PROCESED);
			if (b != null && b)
				return o;
			request.setAttribute(IRequest.PROCESED, true);
		}

        Class<?> rc = resolveClass(o);

		o = traverse(c, rc, o);
		// o = RqlWebMvcConfigurationSupport.SUPPORT().rqlSerialize(o);
		// ObjectEvaluator ev =
		// RqlMongoConfigurationSupport.SUPPORT().objectEvaluator(c);
		// ev.setRoot(rc);
		// o = ev.filter(o);

		return apply(getTraverse(), o);
	}

	public Object xApply(Object o, Class<?> tpe){
		return xApply((String)null, o, tpe);
	}

	@Override
	public Object xApply(Object o) {
		return xApply((String)null, o);
	}

	private Class<?> resolveClass(Object o) {
		if (o instanceof Collection<?> cc) {
            if (cc.isEmpty())
				return o.getClass();
			return resolveClass(cc.iterator().next());
		}
		return o.getClass();
	}

	@Override
	public Object xApply(Object o, String conf) {
		return xApply((String)null, o, conf);
	}

	private String mode = GET_MODE;

	@Override
	public IRequest setMode(String mode) {
		this.mode = mode;
		return this;
	}

	@Override
	public IRequest modeSearch() {
		return setMode(com.gratex.rqlAntlr.mongo.MongoEvaluator.Mode.SEARCH_MODE.value());
	}

	@Override
	public IRequest modeGet() {
		return setMode(com.gratex.rqlAntlr.mongo.MongoEvaluator.Mode.GET_MODE.value());
	}

    @Override
    public Object xApply(String confName, Object o, String conf) {
        if (o == null) return null;

        Class<?> rc = resolveClass(o);

        Config c = confName == null ? RqlMongoConfigurationSupport.SUPPORT().getConfigLoader().load(rc)
                : RqlMongoConfigurationSupport.SUPPORT().getConfigLoader().load(confName);

        return xApply(c, o, conf);
    }

    @Override
	public Object xApply(Config c, Object o, String conf) {
        return xApply(c, o, conf, false);
    }

    @Override
	public Object xApply(Config c, Object o, String conf, boolean selectFirst) {
        if (o == null) return null;

        if (request != null) {
			Boolean b = (Boolean) request.getAttribute(IRequest.PROCESED);
			if (b != null && b)
				return o;
			request.setAttribute(IRequest.PROCESED, true);
		}

		if (conf == null)
			return xApply(RqlWebMvcConfigurationSupport.SUPPORT().rqlSerialize(o));

        Class<?> rc = resolveClass(o);

		if (c == null)
			throw new RuntimeException("unable load config for: " + o.getClass().getName());


		// o = RqlWebMvcConfigurationSupport.SUPPORT().rqlSerialize(o);
		// ObjectEvaluator ev =
		// RqlMongoConfigurationSupport.SUPPORT().objectEvaluator(c);
		// ev.setRoot(rc);
		// o = ev.filter(o);

		String val = (String) c.get(new Path(Arrays.asList(mode, conf)));
		boolean changed = val != null && !val.isEmpty();

		if (request != null) {
			String q = request.getQueryString();
			if (q != null && !q.isEmpty()) {
				if (val == null || val.isEmpty()) {
					val = q;
				} else {
					val = ConfUtils.rqlTemplate(val, q); // "("+val+")&("+q+")";
				}
			}
		}

		if (val == null) {
            o = traverse(c, rc, o);
            return apply(o);
        }

		ITraverse rql;
		if (changed) {
			rql = RqlWebMvcConfigurationSupport.SUPPORT().getRqlArgumentResolver().resolve(val);
			if (rt != null)
				rql = rt.apply(rql);
		} else
			rql = getTraverse();

        if (rql == null) {
            o = traverse(c, rc, o);
            return apply(o);
        }

        Object tmp;
        if(selectFirst){
            XEvalBuilder b = new XEvalBuilder();
            rql.traverse(b);

            XSelect sel = b.xSelect();
            if(sel != null) o = sel.apply(null, o);

            o = traverse(c, rc, o);
            tmp = new XEvalBuilder(false).apply(rql, o);
        }else {
            o = traverse(c, rc, o);
            tmp = (rb != null ? rb.create() : new XEvalBuilder()).apply(rql, o);
        }

        return apply(tmp);

//		return apply(rql, o, selectFirst);
	}

	// -----------------------------------------------------------------------------------------------------------------------------

	class Op {
		String nm;

		public Op(String nm) {
			this.nm = nm;
		}

		String name;
		Object value = null;

		List<Op> childs = new ArrayList<>();

		void toMap(Map<String, Object> m) {
			if (value != null) {
				m.put(name + "_" + nm, value);
			} else if (!childs.isEmpty()) {
				int j = 0;
				for (Op o : childs) {
					if (o.childs.isEmpty())
						o.toMap(m);
					else {
						Map<String, Object> n = new LinkedHashMap<>();
						o.toMap(n);
						m.put(nm + "_" + j, n);
						j++;
					}
				}
			}
		}
	}

	Map<String, Object> n = null;

	@Override
	public Map<String, Object> searchMap() {
		if (n != null)
			return n;

		ITraverse tx = getTraverse();
		if (tx == null)
			return null;

		Op op = (Op) tx.traverse(new ListRqlBuilder() {

			@Override
			public Object createOperator(IRqlContext c, IOpType type) {
				return new Op(type.getName());
			}

			@Override
			public Object createOperator(IRqlContext c, IOpType type, String name, Object bvalue) {
				Op o = new Op(type.getName());
				o.name = name;
				o.value = bvalue;
				return o;
			}

			@Override
			public void connect(IRqlContext c, IOpType parentType, Object parent, Object child) {
				Op o = (Op) parent;
				if (child instanceof Op)
					o.childs.add((Op) child);
			}

			@Override
			public Object createOperator(IRqlContext c, IOpType type, List value) {
				Op o = new Op(type.getName());
				boolean ops = false;
				for (Object t : value)
					if (t instanceof Op) {
						o.childs.add((Op) t);
						ops = true;
					}
				if (!ops)
					o.value = value;
				return o;
			}

			@Override
			public Object createValue(ValueType type, String value) {
				return value;
			}

		});

		n = new LinkedHashMap<>();
		op.toMap(n);

		return n;
	}

}
