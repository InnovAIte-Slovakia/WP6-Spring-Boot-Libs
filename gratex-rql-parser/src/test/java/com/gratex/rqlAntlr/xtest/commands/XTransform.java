package com.gratex.rqlAntlr.xtest.commands;

public class XTransform {

	final String xPath;
	final IToValue toValue;
	
	public XTransform(String xPath, IToValue toValue) {
		this.xPath = xPath;
		this.toValue = toValue;
	}
	
	public void apply(Object o){
		
	}
	
}
