package com.gratex.bl.meta

import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

@CompileStatic
class MetaTest {

    @Test
    void simple2() throws Exception{
        Map<String, Object> e = new TestEnt(null)
        //e.name = 'test'
        //e.age = 10

        e.nonExist = '15'

        def s = e.keySet()
        def l = s.size()

        Iterator it = s.iterator()
        for(int i = 0; i < l; i++){
            println(it.next())
        }
    }

    @Test
    void simple1() throws Exception{
        Map<String, Object> e = new TestEnt(null)
        e.name = 'test'
        e.age = 10

        assert e.size() == 2
        assert e.keySet() == ['name', 'age'] as Set

        assert new HashSet(e.values()) == [ 'test', 10 ] as Set
        assert e.get('name') == 'test'
        assert e.get('age') == 10

        assert e.put('name', 'peter') == 'test'

        assert e.size() == 2
        assert new HashSet(e.values()) == [ 'peter', 10 ] as Set

        assert e.remove('name') == 'peter'
        assert ! e.remove('a', 10)

        assert e.size() == 1
        assert new ArrayList(e.values()) == [10]

        assert !e.isEmpty()

        e.abc = 3
        assert e.get('abc') == 3

        assert e.size() == 2

        assert e.keySet() == ['abc', 'age'] as Set
        assert new ArrayList(e.values()) == [10, 3]

        e.clear()

        assert e.isEmpty()
    }

}
