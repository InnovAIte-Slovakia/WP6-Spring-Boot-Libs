package com.gratex.rqlAntlr.mongo.spring;

import com.gratex.rqlAntlr.model.IOpType;
import com.gratex.rqlAntlr.model.ITraverse;
import com.gratex.rqlAntlr.model.Type;
import com.gratex.rqlAntlr.model.ValueType;
import com.gratex.rqlAntlr.model.builder.IRqlContext;
import com.gratex.rqlAntlr.model.builder.NullBuilder;
import com.gratex.rqlAntlr.spring.SpringRql;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class RqlServletFilter implements Filter {

	private final static Logger loger = LoggerFactory.getLogger(RqlServletFilter.class);
	
	@Override
	public void doFilter(final ServletRequest req, ServletResponse res, FilterChain fc) throws IOException, ServletException {
		
		ITraverse o = (ITraverse)req.getAttribute(SpringRql.RQL);
		if(o == null){
			if(req instanceof HttpServletRequest){
				String s = ((HttpServletRequest)req).getQueryString();
				if(s != null && !s.isEmpty()){
					try{
						o = RqlMongoConfigurationSupport.SUPPORT().createRql(s).parse();
						if(o != null) req.setAttribute(SpringRql.RQL, o);
					}catch(Exception exc){
						loger.info(exc.getMessage(), exc);
					}
				}
			}
				
		}
		
		if(o != null){
			o.traverse(new NullBuilder<Object>() {
				@Override
				public Object createValue(IOpType t, int index, ValueType type, String value) {
					return value;
				}

				@Override
				public Object createOperator(IRqlContext c, IOpType type, String name, Object value) {
					if(type == Type.eq){
						String nm = RqlMongoConfigurationSupport.SUPPORT().rewrite(name);
						if(nm != null){
							HttpServletRequest r = (HttpServletRequest)req;
							r.setAttribute(nm, value.toString());
						}
					}
					return null; 
				}
				
			});
		}
		
		fc.doFilter(req, res);		
	}
	
	@Override
	public void init(FilterConfig fc) throws ServletException {}

	@Override
	public void destroy() {}
	
}
