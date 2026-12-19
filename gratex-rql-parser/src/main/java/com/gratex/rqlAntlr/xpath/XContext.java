package com.gratex.rqlAntlr.xpath;

import org.antlr.v4.runtime.misc.Interval;
import org.apache.commons.jxpath.ClassFunctions;
import org.apache.commons.jxpath.FunctionLibrary;
import org.apache.commons.jxpath.JXPathContext;

import java.math.BigDecimal;
import java.time.*;

public class XContext {

  public static final JXPathContext sharedContext;
  static {
    sharedContext = JXPathContext.newContext(null);
    FunctionLibrary fl = new FunctionLibrary();
    fl.addFunctions( new ClassFunctions(String.class, "string") );
    fl.addFunctions( new ClassFunctions(Integer.class, "int") );
    fl.addFunctions( new ClassFunctions(Long.class, "long") );
    fl.addFunctions( new ClassFunctions(BigDecimal.class, "bigdecimal") );
    
    fl.addFunctions( new ClassFunctions(LocalDate.class, "localdate") );
    fl.addFunctions( new ClassFunctions(LocalDateTime.class, "localdatetime") );
    
    fl.addFunctions( new ClassFunctions(ZonedDateTime.class, "datetime") );

    fl.addFunctions( new ClassFunctions(Period.class, "period") );
    fl.addFunctions( new ClassFunctions(Duration.class, "duration") );
    fl.addFunctions( new ClassFunctions(Interval.class, "interval") );
    sharedContext.setFunctions(fl);
    sharedContext.setLenient(true);
  }

}
