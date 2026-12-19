package com.gratex.rqlAntlr.xpath;

import com.gratex.rqlAntlr.spring.RqlWebMvcConfigurationSupport;

public class XFlike extends Like{

  public XFlike(String xPath, String value) {
    super(xPath, value);
  }

  @Override
  protected boolean matches(String v) {
    return  RqlWebMvcConfigurationSupport.SUPPORT().fuzzySearch(value, v);
  }

}
