package com.gratex.bl.controller;


import groovy.transform.CompileStatic;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.util.MultiValueMap;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

@CompileStatic
public interface JsonRestSetLocation {

    default MultiValueMap<String, String> setLocation(boolean create, String entityId, HttpServletRequest request ) {
        return setLocation(create, entityId,  request, 0);
    }

    default MultiValueMap<java.lang.String,java.lang.String> setLocation(boolean create, String entityId, HttpServletRequest request, int removeSlashes ) {
        String useAbsoluteLocation=request.getHeader("x-absolutelocation");

        String uri = create && "true".equals(useAbsoluteLocation)?
                request.getRequestURL().toString():
                request.getRequestURI();

        int fromIndex = uri.length();
        if ( !create)
            removeSlashes++;  //for update remove the existing entityId as it might be overriden

        for ( int i = 0 ; i < removeSlashes ; i++ ) {
            fromIndex = uri.lastIndexOf('/', fromIndex -1);
        }

        uri = uri.substring(0,fromIndex);

        HttpHeaders headers = new HttpHeaders();

        if(Boolean.TRUE.equals(request.getAttribute("dontSendlocation"))) {
            // nic
        }else{
            UriComponents location = UriComponentsBuilder.fromPath(uri + "/{id}").buildAndExpand(entityId);
            headers.setLocation(location.toUri());
        }
        return headers.asMultiValueMap();
    }
}
