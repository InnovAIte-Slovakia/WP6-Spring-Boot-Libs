package com.gratex.rqlAntlr.xtest;

import com.gratex.rqlAntlr.xpath.XEvalBuilder;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;

public class XGTest {

	@Test
	public void test01(){
		XEvalBuilder b = new XEvalBuilder();
		Object val = b.apply(new com.gratex.rqlAntlr.xpath.XRql("f.g=2").parse(), new HashMap<String, Object>(){{
			put("f", new HashMap<String, Object>(){{
				put("g", 2);
			}});
		}});
		Assertions.assertNotNull(val);
	}
	
	@Test
	public void test02(){
		XEvalBuilder b = new XEvalBuilder();
		Object val = b.apply(new com.gratex.rqlAntlr.xpath.XRql("xLt(/f,3)").parse(), new HashMap<String, Object>(){{
			put("f", 2);
		}});
		Assertions.assertNotNull(val);
	}
	
	@Test
	public void test03(){
		XEvalBuilder b = new XEvalBuilder();
		Object val = b.apply(new com.gratex.rqlAntlr.xpath.XRql("xGt(/f,1)").parse(), new HashMap<String, Object>(){{
			put("f", 2);
		}});
		Assertions.assertNotNull(val);
	}
	
	@Test
	public void test04(){
		XEvalBuilder b = new XEvalBuilder();
		Object val = b.apply(new com.gratex.rqlAntlr.xpath.XRql("xEq(/f,1)").parse(), new HashMap<String, Object>(){{
			put("f", 2);
		}});
		Assertions.assertNull(val);
	}

	@Test
	public void test05(){
		XEvalBuilder b = new XEvalBuilder();
		Object val = b.apply(new com.gratex.rqlAntlr.xpath.XRql("xExtract(/b, /a)").parse(),
			new ArrayList<Object>(){{
				add(new HashMap<String, Object>(){{
					put("a", 1);
					put("b", new ArrayList<Object>(){{
						add(new HashMap<String, Object>(){{
							put("c", "1.1");
						}});
						add(new HashMap<String, Object>(){{
							put("c", "1.2");
						}});
					}});
				}});
				add(new HashMap<String, Object>(){{
					put("a", 2);
					put("b", new ArrayList<Object>(){{
						add(new HashMap<String, Object>(){{
							put("c", "2.1");
						}});
						add(new HashMap<String, Object>(){{
							put("c", "2.2");
						}});
					}});
				}});
			}}

		);
		Assertions.assertEquals("[{c=1.1, a=1}, {c=1.2, a=1}, {c=2.1, a=2}, {c=2.2, a=2}]", val.toString());
	}

	@Test
	public void test06(){
		XEvalBuilder b = new XEvalBuilder();
		Object val = b.apply(new com.gratex.rqlAntlr.xpath.XRql("first()").parse(),
			new ArrayList<Object>(){{
				add(new HashMap<String, Object>(){{
					put("a", 1);
					put("b", new ArrayList<Object>(){{
						add(new HashMap<String, Object>(){{
							put("c", "1.1");
						}});
						add(new HashMap<String, Object>(){{
							put("c", "1.2");
						}});
					}});
				}});
				add(new HashMap<String, Object>(){{
					put("a", 1);
					put("b", new ArrayList<Object>(){{
						add(new HashMap<String, Object>(){{
							put("c", "2.1");
						}});
						add(new HashMap<String, Object>(){{
							put("c", "2.2");
						}});
					}});
				}});
			}}

		);
		Assertions.assertEquals("{a=1, b=[{c=1.1}, {c=1.2}]}", val.toString());
	}
}
