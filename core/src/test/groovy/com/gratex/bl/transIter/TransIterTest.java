package com.gratex.bl.transIter;

import com.gratex.bl.util.ConversionUtils;
import org.junit.jupiter.api.Test;

public class TransIterTest {

    @Test
    public void test01(){
        ConversionUtils u = new ConversionUtils();
        System.out.println(u.transliterate("v\u00FDrobca \u0413 \u03A9", "Any-Latin"));
    }

}
