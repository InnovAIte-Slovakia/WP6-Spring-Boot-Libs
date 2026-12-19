package com.gratex.rqlAntlr.spring;

import com.gratex.rqlAntlr.Rql;
import com.gratex.rqlAntlr.match.MtNode;
import com.gratex.rqlAntlr.match.RqlMatcher;
import com.gratex.rqlAntlr.model.ITraverse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.servlet.mvc.condition.RequestCondition;

public class RqlCondition implements RequestCondition<RqlCondition>{

//	private final RqlMapping mapping;
	private final MtNode[] n;
	private final RqlFactory rqlFactory;
	
	public RqlCondition(RqlMapping mapping, RqlFactory rqlFactory) {
		this.rqlFactory = rqlFactory;
		n = new MtNode[mapping.value().length];
		for(int i = 0; i < n.length; i++) {
			n[i] = new RqlMatcher(mapping.value()[i]).build();
		}
	}

	@Override
	public RqlCondition combine(RqlCondition c) {
		return this;
	}

	@Override
	public int compareTo(RqlCondition c1, HttpServletRequest c2) {
		return 0;
	}

	@Override
	public RqlCondition getMatchingCondition(HttpServletRequest r) {
		ITraverse o = (ITraverse)r.getAttribute(SpringRql.RQL);
		if(o == null){
			String s = r.getQueryString();
			if(s != null && !s.isEmpty()){
				o = createRql(s).parse();
				r.setAttribute(SpringRql.RQL, o);
			}
		}
		return o != null && match(o) ? this : null;
	}

	boolean match(ITraverse o){
		for(MtNode tmp : n) {
			if(tmp.match(o)) {
				return true;
			}
		}
		return false;
	}
	
	protected Rql createRql(String s){
		if(rqlFactory != null){
			return rqlFactory.createRql(s);
		}
		return new Rql(s);
	}
	
}
