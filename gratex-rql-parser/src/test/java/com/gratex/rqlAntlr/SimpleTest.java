package com.gratex.rqlAntlr;

import com.gratex.rqlAntlr.model.ITraverse;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

 public class SimpleTest {

  @Test public void test12(){
    ITraverse o = new Rql("and(eq(mySubordinates,true),or(and(eq(_type,LE),in(state,(approvedByPBO,approvedByLeader))),and(in(_type,(PUR,EMP,ETR,ABS,UR,BTR,BTRC)),eq(state,initial))))").parse();
    Assertions.assertNotNull(o);
  }


     @Test public void test11(){
         ITraverse o = new Rql("in(requester,(ajafarov,currentUser()))").parse();
         Assertions.assertNotNull(o);
     }

}
