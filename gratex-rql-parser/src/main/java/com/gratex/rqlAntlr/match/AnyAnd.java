package com.gratex.rqlAntlr.match;

public class AnyAnd extends AnyAndOr{

	public AnyAnd(MtNode forChild) {
		super("and", forChild);
	}

  public AnyAnd(GlobalParam p) {
    super("and", p);
  }

}
