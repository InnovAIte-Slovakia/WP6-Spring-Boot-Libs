package com.gratex.rqlAntlr.mongo.spring;

import com.gratex.rqlAntlr.conf.IRequest;
import com.gratex.rqlAntlr.conf.Request;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

public class RequestArrumentResolver implements HandlerMethodArgumentResolver {
	
//	private final ConfigArgumentResolver cnf;
//	private final RqlArgumentResolver rql;
	
	public RequestArrumentResolver() { // ConfigArgumentResolver cnf, RqlArgumentResolver rql
//		this.cnf = cnf;
//		this.rql = rql;
	}

	@Override
	public boolean supportsParameter(MethodParameter parameter) {
		return IRequest.class.equals(parameter.getParameterType());
	}

	@Override
	public IRequest resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer, NativeWebRequest webRequest, WebDataBinderFactory binderFactory) throws Exception {
		Object tmp = webRequest.getNativeRequest();
		Object r = webRequest.getNativeResponse();
		if(tmp instanceof HttpServletRequest && r instanceof HttpServletResponse ){
			return new Request((HttpServletRequest)tmp, (HttpServletResponse)r); 
//								cnf.resolveArgument(parameter, mavContainer, webRequest, binderFactory), 
//								rql.resolveArgument(parameter, mavContainer, webRequest, binderFactory));
		}
		return null;
	}
	
}
