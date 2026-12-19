package com.gratex.meta;

import com.gratex.bl.meta.IMeta;
import com.gratex.bl.meta.MetaCompiler;
import com.gratex.bl.meta.TestEnt;
import com.gratex.bl.meta.compiler.JavaSourceFromString;
import com.gratex.bl.meta.compiler.MetaJavaCompiler;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CompilerTest {

    @Test
    public void simple() throws Exception{
        MetaJavaCompiler compiler = new MetaJavaCompiler();
        List<JavaSourceFromString> l = new ArrayList<>();
        l.add(new JavaSourceFromString("a.t.A", "package a.t; public class A {}"));
        l.add(new JavaSourceFromString("a.t.B", "package a.t; public class B {}"));
        Map<String, byte[]> r = compiler.compile(l);
        System.out.println(r);
    }

    @Test
    public void template() throws Exception{
        IMeta m = MetaCompiler.meta(TestEnt.class);
        System.out.println(m);
    }

}
