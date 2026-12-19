package com.gratex.bl.config;


import com.fasterxml.jackson.databind.JsonNode;
import com.gratex.bl.entity.RootEntity;
import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.bl.json.mapper.WebObjectMapper;
import com.gratex.bl.mapper.serializers.read.WebMappingJackson2HttpMessageConverter;
import com.gratex.bl.meta.MapObject;
import com.gratex.bl.object.ListExt;
import com.gratex.bl.object.MapExt;
import com.gratex.bl.util.JsonUtils;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;

import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Map;

@Configuration
public class WebJsonBeanConfig implements ApplicationContextAware {

    ApplicationContext context;

    @Value("${application.serialization.ignore:_id}")
    private String[] ignoreFields;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        context = applicationContext;
    }

    private static Method getMethod(Class c, String m){
        String get = "get"+m.substring(0, 1).toUpperCase()+m.substring(1);
        for(Method t : c.getMethods()) if(t.getName().equals(get)) return t;
        return null;
    }

    public static MapExt processMapExt(MapExt e, Class c) throws Exception {
        if(c == null) return e;

        MapExt nm;
        if(e instanceof MapObject){
            nm = e;
        }else{
            nm = MapExt.create(e.getModel(), e);
            if(! ( nm instanceof MapObject) ){
                nm = (MapExt) c.getConstructor().newInstance();
            }
        }

        for(Map.Entry<String, Object> v : e.entrySet()){
            if(v.getValue() instanceof ListExt){
                Method m = getMethod(c, v.getKey());
                Type x = ((ParameterizedType) m.getGenericReturnType()).getActualTypeArguments()[0];
                processListExt((ListExt) v.getValue(), (Class) x);
                nm.put(v.getKey(), v.getValue());
            }else if (v.getValue() instanceof MapExt){
                Method m = getMethod(c, v.getKey());
                Class tpe = m == null ? null : m.getReturnType();
                nm.put(v.getKey(), processMapExt((MapExt) v.getValue(), tpe ) );
            }else{
                nm.put(v.getKey(), v.getValue());
            }
        }

        return nm;
    }

    public static void processListExt(ListExt e, Class c) throws Exception {
        if(c == null) return;

        ArrayList<Object> l = new ArrayList<>(e.size());
        for(Object z : e){
            if(z instanceof ListExt){
                processListExt((ListExt) z, c);
            }else  if (z instanceof MapExt){
                l.add( processMapExt((MapExt) z, c) );
            }
        }

        e.clear();
        e.addAll(l);
    }

    @Bean
    public MappingJackson2HttpMessageConverter mappingJackson2HttpMessageConverter(){
        return new WebMappingJackson2HttpMessageConverter(new WebObjectMapper(context, ignoreFields).mapper()){

            @Override
            public boolean canWrite(@Nullable Type type, Class<?> clazz, @Nullable MediaType mediaType) {
                if(byte[].class.isAssignableFrom(clazz)){
                    return false;
                }
                boolean ok = super.canWrite(type, clazz, mediaType);
                return ok;
            }

            @Override
            public RootEntity convert(JsonNode n, Class t) {
                try {
                    TransactionContext tctx = context.getBean(TransactionContext.class);
                    RootEntity r = (RootEntity) t.getConstructor().newInstance();
                    RootEntity nr = (RootEntity)JsonUtils.deserializeEntity(n, r.getModel(), tctx, getObjectMapper());
//                    nr.set_deserializedFrom(n);
                    return (RootEntity) processMapExt(nr, nr.getClass());
                }catch (Exception exc){
                    throw new RuntimeException(exc.getMessage(), exc);
                }
            }
        };
    }

}
