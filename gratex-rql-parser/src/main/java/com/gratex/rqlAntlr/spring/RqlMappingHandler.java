package com.gratex.rqlAntlr.spring;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.web.servlet.mvc.condition.RequestCondition;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.lang.reflect.Method;
import java.util.Map;

//import com.gratex.rqlAntlr.conf.IConfig;
//import com.gratex.rqlAntlr.conf.IConfigLoader;
//import com.gratex.rqlAntlr.conf.IConfingElement;

//import org.springframework.core.annotation.AnnotationUtils;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.servlet.mvc.condition.ConsumesRequestCondition;
//import org.springframework.web.servlet.mvc.condition.HeadersRequestCondition;
//import org.springframework.web.servlet.mvc.condition.ParamsRequestCondition;
//import org.springframework.web.servlet.mvc.condition.PatternsRequestCondition;
//import org.springframework.web.servlet.mvc.condition.ProducesRequestCondition;
//import org.springframework.web.servlet.mvc.condition.RequestCondition;
//import org.springframework.web.servlet.mvc.condition.RequestMethodsRequestCondition;
//import org.springframework.web.servlet.mvc.method.RequestMappingInfo;

public class RqlMappingHandler extends RequestMappingHandlerMapping {
	private final static Logger log = LoggerFactory.getLogger(RqlMappingHandler.class);

	@Autowired
	ApplicationContext context = null;

	private RqlFactory rqlFactory = null;
	
	public RqlFactory getRqlFactory() {
		if(rqlFactory == null){
			try{
				Map<String, RqlFactory> b = context.getBeansOfType(RqlFactory.class); 
				if(!b.isEmpty())
				 {
					rqlFactory = b.values().iterator().next(); // ber prvy
				}
			}catch(Exception e){ log.error(e.getMessage(), e); } //
		}
		return rqlFactory; 
	}
	
	public void setRqlFactory(RqlFactory rqlFactory) { this.rqlFactory = rqlFactory; }
	
	@Override
    protected RequestCondition<?> getCustomMethodCondition(Method method) {
    	RqlMapping methodAnnotation = method.getAnnotation(RqlMapping.class);
    	if(methodAnnotation != null) {
			return createCondition(methodAnnotation);
		}
    	
//    	RqlConf cnf = method.getAnnotation(RqlConf.class);
//    	if(cnf != null) return createCondition(cnf, method);
    	
        return null;
    }

    protected RqlCondition createCondition(RqlMapping m) {
        return new RqlCondition(m, getRqlFactory());
    }
    
//    private IConfig config = null; 
    
//    protected ConfCondition createCondition(RqlConf a, Method m) {
//    	if(config == null){
//    		Map<String, IConfigLoader> b = context.getBeansOfType(IConfigLoader.class); 
//			if(!b.isEmpty()){
//				IConfigLoader l = b.values().iterator().next(); // ber prvy
//				config = l.load();
//			}
//    	}
//    	List<IConfingElement> ce = config.get(a.value().isEmpty() ? m.getName() : a.value());
//    	//ce.
//    	return new ConfCondition(getRqlFactory(), ce);
//    }

    // ---------------------------------------------------------------------------------------------------------------------
    
//  @Override
//	protected RequestMappingInfo getMappingForMethod(Method method, Class<?> handlerType) {
//		RequestMappingInfo info = null;
//		RequestMapping methodAnnotation = AnnotationUtils.findAnnotation(method, RequestMapping.class);
//		if (methodAnnotation != null) {
//			RequestCondition<?> methodCondition = getCustomMethodCondition(method);
//			info = createRequestMappingInfo(methodAnnotation, methodCondition);
//			RequestMapping typeAnnotation = AnnotationUtils.findAnnotation(handlerType, RequestMapping.class);
//			if (typeAnnotation != null) {
//				RequestCondition<?> typeCondition = getCustomTypeCondition(handlerType);
//				info = createRequestMappingInfo(typeAnnotation, typeCondition).combine(info);
//			}
//		}
//		return info;
//	}
//    
//    private RequestMappingInfo createRequestMappingInfo(RequestMapping annotation, RequestCondition<?> customCondition) {
//		String[] patterns = resolveEmbeddedValuesInPatterns(annotation.value());
//		return new RequestMappingInfo(
//				new PatternsRequestCondition(patterns, getUrlPathHelper(), getPathMatcher(), this.useSuffixPatternMatch(), this.useTrailingSlashMatch(), this.getFileExtensions()),
//				new RequestMethodsRequestCondition(annotation.method()),
//				new ParamsRequestCondition(annotation.params()),
//				new HeadersRequestCondition(annotation.headers()),
//				new ConsumesRequestCondition(annotation.consumes(), annotation.headers()),
//				new ProducesRequestCondition(annotation.produces(), annotation.headers(), getContentNegotiationManager()),customCondition
//			);
//	}
    
    // ---------------------------------------------------------------------------------------------------------------------
    
//	@Override
//	protected RqlTypeCondition getCustomTypeCondition(Class<?> handlerType) {
//		RqlMapping methodAnnotation = handlerType.getAnnotation(RqlMapping.class);
//    	if(methodAnnotation == null) return null;
//    	return createTypeCondition(methodAnnotation);
//	}
//    
//	private RqlTypeCondition createTypeCondition(RqlMapping m) {
//        return new RqlTypeCondition(m);
//    }
	
}
