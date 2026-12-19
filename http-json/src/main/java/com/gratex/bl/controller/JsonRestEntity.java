package com.gratex.bl.controller;

import com.gratex.bl.service.JsonSchemaEntityService;

import java.util.Map;


/**
 * Marker interfaces for Spring lookup
 */
public interface JsonRestEntity<T extends JsonSchemaEntityService> extends JsonRest<T> {

    Map getDoc();
}
