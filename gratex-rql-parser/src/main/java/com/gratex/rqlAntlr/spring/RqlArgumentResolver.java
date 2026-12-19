package com.gratex.rqlAntlr.spring;

import com.gratex.rqlAntlr.model.ITraverse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

public class RqlArgumentResolver implements HandlerMethodArgumentResolver {
	
	private final RqlFactory rqlFactory;
	public RqlArgumentResolver(RqlFactory rqlFactory) {
		this.rqlFactory = rqlFactory;
	}
	
	@Override
	public boolean supportsParameter(MethodParameter parameter) {
		return ITraverse.class.equals(parameter.getParameterType());
	}
	
	public ITraverse resolve(String q){
		return rqlFactory.createRql(q).parse();
	}
	
	public ITraverse resolve(HttpServletRequest r){
		ITraverse o = (ITraverse)r.getAttribute(SpringRql.RQL);
		if(o != null) {
			return o;
		}
		
		String s = r.getQueryString();
		if(s != null && !s.isEmpty()){
			o =  rqlFactory.createRql(s).parse();
			r.setAttribute(SpringRql.RQL, o);
			return o;
		}	
		
		return null;
	}
	
	@Override
	public ITraverse resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer, NativeWebRequest webRequest, WebDataBinderFactory binderFactory) throws Exception {		
		Object tmp = webRequest.getNativeRequest();
		if(tmp instanceof HttpServletRequest r){
            return resolve(r);
		}
		return null;
	}

}
