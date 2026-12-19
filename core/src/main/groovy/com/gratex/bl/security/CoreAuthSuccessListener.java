package com.gratex.bl.security;

import org.springframework.security.core.Authentication;

public interface CoreAuthSuccessListener {

    String getUserNameAttribute();

    void onApplicationEvent(Authentication event);

}
