package com.gratex.rqlAntlr.xpath;

import org.apache.commons.jxpath.CompiledExpression;
import org.apache.commons.jxpath.JXPathContext;

import java.util.Iterator;
import java.util.Map;

public abstract class Like extends XNode{

  protected final String xPath;
  protected final boolean simple;
  protected final String value;

  public String path(){
      return xPath;
  }

    public String value(){
        return value;
    }

  public Like(String xPath, String value) {
    this.xPath = xPath;
    simple = isSimple(xPath);
    this.value = value;
  }

  protected CompiledExpression p = null;

  protected abstract boolean matches(String v);

  @Override
  public Object apply(JXPathContext inC, Object o) {
    if(xPath.startsWith("[]")){
      if(p == null)
	 {
		p = JXPathContext.compile(xPath.substring(2)); // .newContext(o)
	}
      Iterator<?> i = p.iterate(get(inC, o));
      //if(pt == null) pt = Pattern.compile(value, Pattern.CASE_INSENSITIVE);

      while(i.hasNext()){
        //Matcher m = pt.matcher(i.next().toString());
        //if(m.find()) return o;
        if(matches(i.next().toString())) {
			return o;
		}
      }
      return null;
    }

    Object v;
    if(simple && o instanceof Map){
      v = ((Map)o).get(xPath);
    }else{
      if(p == null)
	 {
		p = JXPathContext.compile(xPath); // .newContext(o)
	}
      JXPathContext c = get(inC, o);
      v = p.getValue(c);
    }
    v = xConvert(v);

    if(v == null) {
		return null;
	}

    //if(pt == null) pt = Pattern.compile(value, Pattern.CASE_INSENSITIVE);
    //Matcher m = pt.matcher(v.toString());
    //if(m.find()) return o;
    if(matches(v.toString())) {
		return o;
	}

    return null;

  }


  @Override
  protected int order() { return TRANSFORM; }

  @Override
  public boolean simple() { return simple; }

}
