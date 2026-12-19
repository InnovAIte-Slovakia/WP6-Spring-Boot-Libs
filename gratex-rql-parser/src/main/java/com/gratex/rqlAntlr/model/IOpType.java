package com.gratex.rqlAntlr.model;

import java.util.List;

/**
 * @see com.gratex.rqlAntlr.model.builder.IRqlBuilder
 * @see com.gratex.rqlAntlr.model.builder.RqlBuilder
 * @see com.gratex.rqlAntlr.model.builder.ListRqlBuilder
 *
 * @see com.gratex.rqlAntlr.model.builder.IOperatorBuilder
 * @see com.gratex.rqlAntlr.model.builder.AbstractOperatorBuilder
 */
public interface IOpType {
	int N = -1;
	
	String getName();

	int getMinArgs();
	
	int getMaxArgs();

  /**
   * if(true) vola 
   * @see com.gratex.rqlAntlr.model.builder.IRqlBuilder#createOperator(com.gratex.rqlAntlr.model.builder.IRqlContext, com.gratex.rqlAntlr.model.IOpType, java.lang.String, java.lang.Object)
   * @see com.gratex.rqlAntlr.model.builder.IOperatorBuilder#createOperator(com.gratex.rqlAntlr.model.builder.IRqlContext, com.gratex.rqlAntlr.model.IOpType, java.lang.String, java.lang.Object)
   * @see com.gratex.rqlAntlr.model.builder.IOperatorBuilder#createOperator(com.gratex.rqlAntlr.model.IOpType, java.lang.String, java.lang.Object)
   */
  boolean isComparator();

  /**
   * if(true) vola 
   * @see com.gratex.rqlAntlr.model.builder.IRqlBuilder#createOperator(com.gratex.rqlAntlr.model.builder.IRqlContext, com.gratex.rqlAntlr.model.IOpType, java.util.List)
   * @see com.gratex.rqlAntlr.model.builder.IOperatorBuilder#createOperator(com.gratex.rqlAntlr.model.builder.IRqlContext, com.gratex.rqlAntlr.model.IOpType, java.util.List)
   * @see com.gratex.rqlAntlr.model.builder.IOperatorBuilder#createOperator(com.gratex.rqlAntlr.model.IOpType, java.util.List)
   */
  boolean isConnect();

  List<Integer> fieldIndex();

//	public boolean isDefault();
}
