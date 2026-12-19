package com.gratex.rqlAntlr.match;

public class AnyOr extends AnyAndOr{

	public AnyOr(MtNode forChild) {
		super("or", forChild);
	}

  public AnyOr(GlobalParam p) {
    super("or", p);
  }
}
