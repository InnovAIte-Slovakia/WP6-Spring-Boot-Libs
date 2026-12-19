package com.gratex.rqlAntlr.model.builder;

import com.gratex.rqlAntlr.model.IOpType;
import com.gratex.rqlAntlr.model.ValueType;

/**
 * The Interface IValueBuilder.
 * 
 * TODO Fill out comments
 * Functionality:
 * Methods info:
 * Immutable info:
 * Sample usage:
 *
 * @param <T> the generic type
 */
public interface IValueBuilder<T> {

	/**
	 * Creates the value.
	 * 
	 * TODO Fill out comments
	 * Detailed information:
	 * Sample usage:
	 *
	 * @param type the type
	 * @param value the value
	 * @return the t
	 */
    T createValue(IOpType t, int index, ValueType type, String value);
	
}
