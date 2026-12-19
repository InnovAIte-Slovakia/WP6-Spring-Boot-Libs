package com.gratex.bl.boot.cache;

import com.gratex.bl.exception.FrameworkException;
import com.gratex.bl.exception.code.InfrastructureExceptions;

import java.util.HashMap;

public class Exceptions {

    public static FrameworkException missing(Object code, String provider) {
        return new FrameworkException(InfrastructureExceptions.CACHE_MISSING_ITEM, new HashMap<String, Object>() {{
            put("code", code);
            put("providerType", provider);
        }}, null, code, provider);
    }

    public static FrameworkException duplicate(Object code, String provider) {
        return new FrameworkException(InfrastructureExceptions.CACHE_DUPLICATE_ITEM, new HashMap<String, Object>() {{
            put("code", code);
            put("providerType", provider);
        }}, null, code, provider);
    }

}
