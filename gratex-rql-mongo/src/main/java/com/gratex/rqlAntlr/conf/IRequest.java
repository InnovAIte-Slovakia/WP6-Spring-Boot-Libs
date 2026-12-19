package com.gratex.rqlAntlr.conf;

import com.gratex.rqlAntlr.model.ITraverse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.gtx.config.Config;

import java.util.Collection;
import java.util.Map;

public interface IRequest {
	String PROCESED = "com.gratex.rqlAntlr.conf.IRequest.PROCESED";
	
	ITraverse getTraverse();
	
	IRequest with(IRequestTraverse t);
	IRequest with(IRequestBuilder t);
	IRequestTraverse requestTraverse();
	
	
	HttpServletRequest getHttpServletRequest();
	
	HttpServletResponse getHttpServletResponse();

	/** -1 not set */
    int getOffset();
	
	/** -1 not set */
    int getLimit();

    /** -1 not set */
    IRequest setOffsetOverride(int offset);

    /** -1 not set */
    IRequest setLimOverride(int limit);

    int getLimOverride();

    int getOffsetOverride();

	/** -1 not set */
    IRequest setOffset(int offset);
	
	/** -1 not set */
    IRequest setLimit(int limit);
	
	void userRange();
	
	/** offset sa pouzije z inputu */
    IRequest setContentRange(long limit);
	
	IRequest setContentRange(long offset, long limit);

  /** if size == -1 use 0/* */
  IRequest setContentRange(long offset, long limit, long size);

	/**
	 * funkcionalne : takze cool <br> 
	 * return r.setContentRange(list); 
	 */
    <T extends Collection<?>> T setContentRange(T col);
	
	<T extends Collection<?>> T setContentRange(T c, long size);
		
	/**
	 * zaaplikuje pagging
	 */
    Object apply(Object o);
	
	IRequest setMode(String mode);

	IRequest modeSearch();
	
	IRequest modeGet();
	
	/**
	 * zaaplikuje rql nad custom object
	 */
    Object xApply(Object o);
	
	Object xApply(Object o, Class<?> tpe);

	Object xApply(String confName, Object o);

	Object xApply(String confName, Object o, Class<?> tpe);

	Object xApply(Config conf, Object o);

	Object xApply(Config conf, Object o, Class<?> tpe);

	Object xApply(Object o, String conf);
	
	Object xApply(String confName, Object o, String conf);

    Object xApply(Config config, Object o, String conf);

    Object xApply(Config c, Object o, String conf, boolean selectFirst);

	Map<String, Object> searchMap();
	
}
