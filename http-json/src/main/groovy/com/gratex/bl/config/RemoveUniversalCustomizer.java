package com.gratex.bl.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.tags.Tag;
import org.springdoc.core.customizers.OpenApiCustomizer;

import java.util.ArrayList;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

public class RemoveUniversalCustomizer implements OpenApiCustomizer {

    @Override
    public void customise(OpenAPI openApi) {
        ArrayList<String> i = new ArrayList<>();

        openApi.getTags().removeIf(new Predicate<Tag>() {
            @Override
            public boolean test(Tag tag) {
                return "universal-api-controller".equals(tag.getName());
            }
        });

        openApi.getPaths().forEach(new BiConsumer<String, PathItem>() {
            @Override
            public void accept(String s, PathItem pathItem) {
                if(pathItem.getGet() != null && pathItem.getGet().getTags() != null && pathItem.getGet().getTags().contains("universal-api-controller")){
                    i.add(s);
                }
                if(pathItem.getPut() != null && pathItem.getPut().getTags() != null && pathItem.getPut().getTags().contains("universal-api-controller")){
                    i.add(s);
                }
                if(pathItem.getPost() != null && pathItem.getPost().getTags() != null && pathItem.getPost().getTags().contains("universal-api-controller")){
                    i.add(s);
                }
                if(pathItem.getDelete() != null && pathItem.getDelete().getTags() != null && pathItem.getDelete().getTags().contains("universal-api-controller")){
                    i.add(s);
                }
            }
        });

        for(String j : i) {
            openApi.getPaths().remove(j);
        }
    }

}
