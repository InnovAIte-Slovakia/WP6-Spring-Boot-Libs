package com.gratex.rqlAntlr.match.utils;

import com.gratex.rqlAntlr.match.MtNode;
import com.gratex.rqlAntlr.model.ITerm;
import com.gratex.rqlAntlr.model.ITypedValue;

public abstract class CustomValue implements MtNode{
	
	private final boolean encode;
	
	public CustomValue() {
		this(true);
	}
	
	public CustomValue(boolean encode) {
		this.encode = encode;
	}

	@Override
	public boolean match(ITerm t) {
		if(t instanceof ITypedValue tv){
            if(encode){
				String v = tv.getValue(null);
				try { v = org.springframework.web.util.UriUtils.decode(v, "UTF-8");
				} catch (Exception e) {
					throw new RuntimeException(e);
				}
				return match(v);
			}
			return match(tv.getValue(null));
		}
		return false;
	}

	protected abstract boolean match(String v);
}
