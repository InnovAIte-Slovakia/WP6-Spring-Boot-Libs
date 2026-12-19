package com.gratex.rqlAntlr.mongo;

import org.gtx.config.Config;

public class FilterMode {

	final boolean object;

	final AbstractEvaluator evaluator;
	
	public FilterMode(boolean object, AbstractEvaluator evaluator) {
		this.object = object;
		this.evaluator = evaluator;
	}

	public AbstractEvaluator evaluator(){ return evaluator; }

	public Class rootClass(){ return evaluator.root(); }

	public MongoEvaluator.Mode mode(){
		if(evaluator instanceof MongoEvaluator) return ((MongoEvaluator) evaluator).mode();
		return null;
	}

	/** if(true) input bol java object else DbObject */
	public boolean isObject() { return object; }

	/** if(true) dont serialize localddatetime, ... */
	public OutputMode outputMode() { return evaluator.objectMode; }

	public Config config(){ return evaluator.cnf(); }
	
}
