package org.gtx.config.test;

import org.gtx.config.Config;
import org.gtx.config.Lookup;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class Tests {

	@Test
	public void str(){
		Config c  = Config.load(Tests.class.getResourceAsStream("/str.cnf"));
		assertEquals(c.get("a"), "hello world");
		assertEquals(c.get("b"), "hello\nworld");
	}
	
	 @Test
	 public void empty(){
		 Config c  = Config.load(Tests.class.getResourceAsStream("/empty.cnf"));
	 }
	        
    @Test
    public void simple(){
        Config c  = Config.load(Tests.class.getResourceAsStream("/simple.cnf"));
        assertEquals(c.get("a.b.c"), "1");
        assertEquals(c.get("d.e.f"), "str");
    }

    @Test
    public void tree(){
        Config c  = Config.load(Tests.class.getResourceAsStream("/tree.cnf"));
        assertEquals(c.get("a.b"), "1");
        assertEquals(c.get("a.b.c"), "str");
        assertEquals(c.get("a.b.c.d"), "xyz");
        assertEquals(c.get("a.d.e"), "-1");
    }

    @Test
    public void map(){
        Config c  = Config.load(Tests.class.getResourceAsStream("/map.cnf"));
        assertEquals(c.get("a"), new HashMap<Object, Object>(){{
            put("x", "y");
        }});
        assertEquals(c.get("a.b"), Collections.emptyMap());
        assertEquals(c.get("a.b.c"), new LinkedHashMap<Object, Object>(){{
            put("1", "2");
            put("2", "str");
        }});
    }

    @Test
    public void func(){
        Config c = Config.load(Tests.class.getResourceAsStream("/func.cnf"));
        assertEquals(c.function("ifSelect").get("bl#/common/codetable/status#script"), new ArrayList<Object>(){{
            add("scriptName");
            add("_revision");
        }});
        assertEquals(c.function("ifSelect").get("bl#/common%codetable$status.script2"), new ArrayList<Object>(){{
            add("scriptName");
            add("_dateTo");
        }});
    }

    @Test
    public void list(){
        Config c  = Config.load(Tests.class.getResourceAsStream("/list.cnf"));
        assertEquals(c.get("a"), Collections.emptyList());
        assertEquals(c.get("a.b"), Collections.singletonList("1"));
        assertEquals(c.get("a.b.c.d"), new ArrayList<Object>(){{
            add("str");
            add("2.1");
        }});
    }

    @Test
    public void mapList(){
        Config c  = Config.load(Tests.class.getResourceAsStream("/mapList.cnf"));
        assertEquals(c.get("a"), new LinkedHashMap<Object, Object>(){{
            put("a", Collections.emptyList());
            put("b", new ArrayList<Object>(){{
                add("x");
                add("y");
            }});
        }});
        assertEquals(c.get("b"), new ArrayList<Object>(){{
            add(Collections.emptyMap());
            add("1");
            add(new LinkedHashMap<Object, Object>(){{
                put("1", "2");
                put("3", new ArrayList<Object>(){{
                    add("c");
                    add("d");
                }});
            }});
        }});
    }

    @Test
    public void m1m2(){
    	Config c = Config.load(Tests.class.getResourceAsStream("/m1.cnf")).resolve(new Lookup(){
				@Override
				public Config load(String name) {
					return Config.load(Tests.class.getResourceAsStream("/"+name+".cnf"));
				}    		
    	});
    	assertEquals(c.get("a"), new ArrayList<Object>(){{
        add("1"); add("2"); add("3"); add("4"); add("5");
    	}});
    	assertEquals(c.get("b"), new LinkedHashMap<Object, Object>(){{
    		put("1", "a"); put("2", "b"); put("3", "c"); put("4", "d"); 
    		put("x", "y");
    	}});
    	
    	assertEquals(c.get("c.b"), "w");
    	assertEquals(c.get("c.a"), "q");
    	
    	assertEquals(c.get("c.c"), "2");
    	
    	assertEquals(c.get("search.default"), "b");
    	assertEquals(c.get("search.report"), "2");
    	assertEquals(c.get("search.x"), "1");
    	assertEquals(c.get("search.y"), "6");
    }

    @Test
    public void m3m2(){
        Config c = Config.load(Tests.class.getResourceAsStream("/m3.cnf")).resolve(new Lookup(){
            @Override
            public Config load(String name) {
                return Config.load(Tests.class.getResourceAsStream("/"+name+".cnf"));
            }
        });
        assertEquals(c.get("a"), new ArrayList<Object>(){{
            add("1"); add("2"); add("3"); // add("4"); add("5");
        }});
        assertEquals(c.get("b"), new LinkedHashMap<Object, Object>(){{
            put("1", "a"); put("2", "b"); put("3", "c"); put("4", "d");
            put("x", "y");
        }});

        assertNull(c.get("c.b"));
        assertEquals(c.get("c.a"), "q");

        assertEquals(c.get("c.c"), "2");

        assertEquals(c.get("search.default"), "b");
        assertEquals(c.get("search.report"), "2");
        assertEquals(c.get("search.x"), "1");
        assertEquals(c.get("search.y"), "6");
    }

    @Test
    public void m4m2(){
        Config c = Config.load(Tests.class.getResourceAsStream("/m4.cnf")).resolve(new Lookup(){
            @Override
            public Config load(String name) {
                return Config.load(Tests.class.getResourceAsStream("/"+name+".cnf"));
            }
        });
        assertEquals(c.get("a"), new ArrayList<Object>(){{
            add("1"); add("2"); add("3"); add("4"); add("5");
        }});
        assertEquals(c.get("b"), new LinkedHashMap<Object, Object>(){{
            put("1", "a"); put("2", "b"); put("3", "c"); put("4", "d");
            put("x", "y");
        }});

        assertNull(c.get("c.b"));
        assertEquals(c.get("c.a"), "q");

        assertEquals(c.get("c.c"), "2");

        assertEquals(c.get("search.default"), "b");
        assertEquals(c.get("search.report"), "2");
        assertEquals(c.get("search.x"), "1");
        assertEquals(c.get("search.y"), "6");
    }
}
