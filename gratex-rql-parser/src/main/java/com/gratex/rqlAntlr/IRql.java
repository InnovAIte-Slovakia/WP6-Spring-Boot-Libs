package com.gratex.rqlAntlr;

//import org.antlr.runtime.RecognitionException;

import com.gratex.rqlAntlr.match.IRqlTypeFactory;
import com.gratex.rqlAntlr.model.ITraverse;
import com.gratex.rqlAntlr.model.builder.IRqlBuilder;

/**
 * The Interface IRql.
 */
public interface IRql extends IRqlTypeFactory{

	boolean isDnf();
	
	boolean isSimple();
	
	/**
	 * Parses the.
	 */
    ITraverse parse(/*String q*/);
	
	/**
	 * Traverse.
	 */
    Object traverse(/*String q, */IRqlBuilder<?> b);
	
}
