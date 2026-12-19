package com.gratex.rqlAntlr.match.utils;

import com.gratex.rqlAntlr.match.builder.MtBuilder;

import java.util.regex.Pattern;

public class CustomRegexpValue extends CustomValue{
	
	private final Pattern p;
	private final String regex;

	public CustomRegexpValue(String regex, boolean encode) {
		super(encode);
        this.regex = regex;
		p = Pattern.compile(regex);		
	}

	public CustomRegexpValue(String regex){
		this(regex, true);		
	}
	
	@Override
	protected boolean match(String v) {
		return p.matcher(v).matches();
	}

    @Override
    public <T> T traverse(MtBuilder<T> b) {
        T t = b.create(this, "regex_value");
        b.addProperty(t, "regex", regex);
        return t;
    }
}
