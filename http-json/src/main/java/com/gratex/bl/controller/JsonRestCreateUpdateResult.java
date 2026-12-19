package com.gratex.bl.controller;

import com.gratex.rqlAntlr.xpath.XEvalBuilder;
import com.gratex.rqlAntlr.xpath.XRql;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.util.MultiValueMap;

import java.util.Map;

public class JsonRestCreateUpdateResult {

    public static ResponseEntity<Object> getResult(Map responseObject, HttpServletRequest request,@Nullable MultiValueMap<String, String> headers, HttpStatus status){
        Object response = null;
        String h = request.getHeader("X-ResponseRql");
        if ( h != null && !h.isEmpty()) {
            response = new XEvalBuilder().apply(new XRql(h).parse(), responseObject);
        }

        return new ResponseEntity<Object>(
                response,
                headers,
                HttpStatus.CREATED);
    }
}
