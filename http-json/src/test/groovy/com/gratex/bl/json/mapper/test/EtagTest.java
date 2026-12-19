package com.gratex.bl.json.mapper.test;

import com.gratex.bl.etag.BuildInfoETag;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class EtagTest {

    @Test
    public  void sha() throws Exception{
        BuildInfoETag t = new BuildInfoETag();
        String s = BuildInfoETag.toSHA1("abc".getBytes());
        Assertions.assertNotNull(s);
    }

}
