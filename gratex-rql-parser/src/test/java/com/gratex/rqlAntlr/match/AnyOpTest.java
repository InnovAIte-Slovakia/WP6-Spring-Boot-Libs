package com.gratex.rqlAntlr.match;

import com.gratex.rqlAntlr.Rql;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class AnyOpTest {

	@Test public void test01(){
		MtNode n = new RqlMatcher("?('personalNum',*)").build();
		Assertions.assertFalse(n.match(new Rql("firstName=a&surname=b&personalNum=3").parse()));
		Assertions.assertTrue(n.match(new Rql("personalNum=3").parse()));
	}
	
	@Test public void test02(){
		MtNode n = new RqlMatcher("!?('personalNum',*)").build();
		Assertions.assertTrue(n.match(new Rql("firstName=a&surname=b&personalNum=3").parse()));
		Assertions.assertFalse(n.match(new Rql("personalNum=3").parse()));
	}
	
	@Test public void test03(){
		MtNode n = new RqlMatcher("eq('a',*)?&eq('b',*)&&!(eq('a',*)&eq('b',*))").build();
		Assertions.assertTrue(n.match(new Rql("a=1").parse()));
		Assertions.assertTrue(n.match(new Rql("b=1").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1&b=1").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1&c=1").parse()));
	}
	
	// Povinne je vyplnený aspoň jeden parameter. Vyhľadá partnerov spĺňajúcich podmienku zhody so zaslanými atribútmi (z performance dôvodov vyhľadá len prvých 100 partnerov). 
	// V prípade adresy je potrebné zadať aspoň obec alebo PSČ (ak nie je zaslané ani jedno adresa sa považuje za nezadanú). V prípade zadania krstného mena, musí byť zadané aj priezvisko.

	@Test public void test04(){
		MtNode n = new RqlMatcher("(?('zip',*)?&?('city',*)?&?('first',*)?&?('sur',*))&&(!?('first',*))&&(!?('sur',*))").build();
		Assertions.assertTrue(n.match(new Rql("zip=1").parse()));
		Assertions.assertTrue(n.match(new Rql("city=1").parse()));
		Assertions.assertTrue(n.match(new Rql("zip=1&city=1").parse()));
		Assertions.assertTrue(n.match(new Rql("first=1&sur=1").parse()));
		Assertions.assertFalse(n.match(new Rql("first=1").parse()));
		Assertions.assertFalse(n.match(new Rql("sur=1").parse()));
		Assertions.assertTrue(n.match(new Rql("zip=1&first=1&sur=1").parse()));
		Assertions.assertTrue(n.match(new Rql("city=1&first=1&sur=1").parse()));
		Assertions.assertTrue(n.match(new Rql("city=1&zip=1&first=1&sur=1").parse()));
		Assertions.assertTrue(n.match(new Rql("city=1&zip=1&first=1").parse()));
		Assertions.assertTrue(n.match(new Rql("city=1&zip=1&sur=1").parse()));
	}
	
	@Test public void test05(){
		MtNode n = new RqlMatcher("(?('zip',*)?&?('city',*)?&?('first',*)?&?('sur',*))&&(!?('first',*))&&(!?('sur',*))&&!(?('zip',*)&?('city',*))").build();
		Assertions.assertTrue(n.match(new Rql("zip=1").parse()));
		Assertions.assertTrue(n.match(new Rql("city=1").parse()));
		Assertions.assertFalse(n.match(new Rql("zip=1&city=1").parse()));
		Assertions.assertTrue(n.match(new Rql("first=1&sur=1").parse()));
		Assertions.assertFalse(n.match(new Rql("first=1").parse()));
		Assertions.assertFalse(n.match(new Rql("sur=1").parse()));
		Assertions.assertTrue(n.match(new Rql("zip=1&first=1&sur=1").parse()));
		Assertions.assertTrue(n.match(new Rql("city=1&first=1&sur=1").parse()));
		Assertions.assertTrue(n.match(new Rql("city=1&zip=1&first=1&sur=1").parse()));
		Assertions.assertTrue(n.match(new Rql("city=1&zip=1&first=1").parse()));
		Assertions.assertTrue(n.match(new Rql("city=1&zip=1&sur=1").parse()));
	}
	
	@Test public void test06(){
		String m = "(?('zip',*)?&?('city',*)?&?('first',*)?&?('sur',*))"; // povolene stplce
		m+= "&&!(?('first',*))"; // samo first nemoze bit
		m+= "&&!(?('sur',*))"; // samo last nemoze bit
		m+= "&&!(?('zip',*)&?('city',*)&?('first',*)&?('sur',*))"; // a vsetky spolu nemozu bit
		MtNode n = new RqlMatcher(m).build();
		
		Assertions.assertTrue(n.match(new Rql("zip=1").parse()));
		Assertions.assertTrue(n.match(new Rql("city=1").parse()));
		Assertions.assertTrue(n.match(new Rql("zip=1&city=1").parse()));
		Assertions.assertTrue(n.match(new Rql("first=1&sur=1").parse()));
		Assertions.assertFalse(n.match(new Rql("first=1").parse()));
		Assertions.assertFalse(n.match(new Rql("sur=1").parse()));
		Assertions.assertTrue(n.match(new Rql("zip=1&first=1&sur=1").parse()));
		Assertions.assertTrue(n.match(new Rql("city=1&first=1&sur=1").parse()));
		Assertions.assertTrue(n.match(new Rql("city=1&zip=1&first=1").parse()));
		Assertions.assertTrue(n.match(new Rql("city=1&zip=1&sur=1").parse()));		
		Assertions.assertFalse(n.match(new Rql("city=1&zip=1&first=1&sur=1").parse()));
	}
	
// Povinne je vyplnený aspoň jeden parameter. Vyhľadá partnerov spĺňajúcich podmienku zhody so zaslanými atribútmi  
// V prípade adresy je potrebné zadať aspoň obec alebo PSČ (ak nie je zaslané ani jedno adresa sa považuje za nezadanú). 
// V prípade zadania krstného mena, musí byť zadané aj priezvisko.
	
// S_FIRST_NAME[0]=> first
// S_SURNAME[0]=> sur 
// adresa	
// S_STREET[0] => street 
// S_HOUSE_NO[0] => no 
// S_COUNTRY_CODE[0] => state

// S_CITY[0]  => city  
// S_ZIP_CODE[0] = > zip
	
	@Test public void test07(){
		String m = "(?('first',*)?&?('sur',*)?&?('street',*)?&?('no',*)?&?('city',*)?&?('zip',*)?&?('state',*))"; // povolene stplce
		m+= "&&( (:?('first',*))=>(:?('sur',*)) )"; // V prípade zadania krstného mena, musí byť zadané aj priezvisko.
		m+= "&&( ( :?('street',*)||:?('no',*)||:?('state',*) )=>( :?('city',*)||:?('zip',*) ) )"; // V prípade adresy je potrebné zadať aspoň obec alebo PSČ
		
		MtNode n = new RqlMatcher(m).build();
		
		Assertions.assertTrue(n.match(new Rql("zip=1").parse()));
		Assertions.assertTrue(n.match(new Rql("city=1").parse()));
		Assertions.assertTrue(n.match(new Rql("zip=1&city=1").parse()));
		Assertions.assertTrue(n.match(new Rql("first=1&sur=1").parse()));		
		Assertions.assertTrue(n.match(new Rql("sur=1").parse()));
		Assertions.assertTrue(n.match(new Rql("zip=1&first=1&sur=1").parse()));
		Assertions.assertTrue(n.match(new Rql("city=1&first=1&sur=1").parse()));
		Assertions.assertTrue(n.match(new Rql("city=1&zip=1&sur=1").parse()));		
		Assertions.assertTrue(n.match(new Rql("city=1&zip=1&first=1&sur=1").parse()));
		
		Assertions.assertFalse(n.match(new Rql("first=1").parse()));
		Assertions.assertFalse(n.match(new Rql("city=1&zip=1&first=1").parse()));
		Assertions.assertFalse(n.match(new Rql("street=1").parse()));
		Assertions.assertFalse(n.match(new Rql("street=1&no=1").parse()));
		Assertions.assertFalse(n.match(new Rql("street=1&no=1&state=1").parse()));
	}
	
	@Test public void test08(){
		MtNode n = new RqlMatcher(":eq('a',*) <=> :eq('b',*)").build();
		
		Assertions.assertTrue(n.match(new Rql("a=1&b=1").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1").parse()));
		Assertions.assertFalse(n.match(new Rql("b=1").parse()));
		Assertions.assertTrue(n.match(new Rql("c=1").parse()));
	}
	
	@Test public void test09(){
		MtNode n = new RqlMatcher(":eq('a',*) => :eq('b',*)").build();
		
		Assertions.assertTrue(n.match(new Rql("a=1&b=1").parse()));
		Assertions.assertFalse(n.match(new Rql("a=1").parse()));
		Assertions.assertTrue(n.match(new Rql("b=1").parse()));
		Assertions.assertTrue(n.match(new Rql("c=1").parse()));
	}
}
