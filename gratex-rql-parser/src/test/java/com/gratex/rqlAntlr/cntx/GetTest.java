package com.gratex.rqlAntlr.cntx;

import com.gratex.rqlAntlr.Rql;
import com.gratex.rqlAntlr.model.ITraverse;
import com.gratex.rqlAntlr.model.Perdicate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GetTest {

  @Test
  public void test01() {
    ITraverse t1 = new Rql("eq(a,1)&sort(a)").parse();
    ITraverse t2 = new Rql("eq(a,1)&eq(b,2)").parse();

    assertNotNull( new Perdicate(true){ @Override protected boolean doAccept() { return forType("sort"); }}.filterAll(t1) );
    assertNull( new Perdicate(true){ @Override protected boolean doAccept() { return forType("sort"); }}.filterAll(t2) );

    assertEquals(Perdicate.valueOf(t1, "eq", "a"), "1");
    assertNull(Perdicate.valueOf(t1, "eq", "b"));
  }

}
