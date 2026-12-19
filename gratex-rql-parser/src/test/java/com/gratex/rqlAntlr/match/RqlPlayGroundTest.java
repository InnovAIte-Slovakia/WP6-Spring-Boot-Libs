package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.Rql;
import com.gratex.rqlAntlr.model.ITraverse;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class RqlPlayGroundTest {

    @Test
    public void orRqlMatchingRepairShopGpsTest() {
        RqlMatcher m = new RqlMatcher(
                ":|one()[:&{eq,in}(rsId,*)?&eq(servisNumber,*)?&{eq,like}(name,*)?&{eq,like}(regNumber,*)?&eq(rsSortId,*)" +
                        "?&eq(rsMakeId,*)?&eq(gpsLatitude,*)?&eq(gpsLongitude,*)?&eq(categoryId,*)?&{eq,like}(city,*)?&{eq,like}(district,*)" +
                        "?&eq(rsInsuranceId,*)?&eq(contactAspPartNumber,*)?&eq(withoutEyeSv,*)?&eq(invalidVersion,*)?&eq(invalidContract,*)" +
                        "?&eq(onlyWindshieldService,*)?&eq(onlyCarService,*)][:&sort(*)]"
        );
        Assertions.assertFalse(m.match(new Rql("like(city,Bratislava)").parse()));
        Assertions.assertTrue(m.match(new Rql("one()&like(city,Bratislava)").parse()));

        //System.out.println( JsonBuilder.traverse(m.build()) );
    }

    @Test
    public void orRqlMatchingRepairShopTest() {
        RqlMatcher m = new RqlMatcher(
                "/([&{eq,in}(rsId,*)?&eq(servisNumber,*)?&{eq,like}(name,*)?&{eq,like}(regNumber,*)?&eq(rsSortId,*)" +
                        "?&eq(rsMakeId,*)?&eq(gpsLatitude,*)?&eq(gpsLongitude,*)?&eq(categoryId,*)?&{eq,like}(city,*)?&{eq,like}(district,*)" +
                        "?&eq(rsInsuranceId,*)?&eq(contactAspPartNumber,*)?&eq(withoutEyeSv,*)?&eq(invalidVersion,*)?&eq(invalidContract,*)" +
                        "?&eq(onlyWindshieldService,*)?&eq(onlyCarService,*)?&sort(*)])"
        );

        Assertions.assertTrue(m.match(new Rql("like(city,Bratislava)").parse()));
        Assertions.assertFalse(m.match(new Rql("one()&like(city,Bratislava)").parse()));
    }

    @Test
    public void tblNameTest() {
        ITraverse t = new Rql("sort(+tblName)").parse();

        MtNode m1 = new RqlMatcher(":|view()[:&{le,ge}(event,*)?&{eq,ciLike}(dbUserName,*)?&{eq,ciLike}(osUserName,*)?&{eq,ciLike}(hostName,*)?&eq(schemaName,*)?&eq(tableName,*)?&{eq,ciLike}(actionName,*)][:&sort(*)]").build();
        Assertions.assertFalse(m1.match(t));

        MtNode m2 = new RqlMatcher("[:&{eq,ciLike}(tblSchema,*)?&{eq,ciLike}(tblName,*)][:&sort(*)]").build();
        Assertions.assertTrue(m2.match(t));
    }
}
