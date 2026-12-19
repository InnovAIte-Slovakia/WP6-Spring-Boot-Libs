// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.rql.mongo;

import com.gratex.bl.dsl.DslObject;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bson.Document;

import java.util.List;

/**
 * Input for resolving an RQL {@code $lookup}: the lookup field together with
 * its filter, sort and projection, evaluated against the given model.
 */
@Getter
@RequiredArgsConstructor
public class LookupIn{

    private final String name;
    private final DslObject model;
    private final Document query;
    private final Document sort;
    private final List<String> select;
}
