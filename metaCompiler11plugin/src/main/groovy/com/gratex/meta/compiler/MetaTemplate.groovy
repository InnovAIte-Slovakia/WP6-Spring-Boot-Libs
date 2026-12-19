package com.gratex.meta.compiler

import groovy.transform.CompileStatic

@CompileStatic
class MetaTemplate {

    static String typeName(String t){
        return t.replace('$', '.')
    }

    static String typeName(String t, String value){
        String tpe = typeName(t)
        if(t == 'java.time.LocalDate') return 'com.gratex.bl.meta.MetaConversion.toLocalDate('+value+')'
        if(t == 'java.time.LocalDateTime') return 'com.gratex.bl.meta.MetaConversion.toLocalDateTime('+value+')'
        if(t == 'java.math.BigDecimal') return 'com.gratex.bl.meta.MetaConversion.toBigDecimal('+value+')'
        if(t == 'java.math.BigInteger') return 'com.gratex.bl.meta.MetaConversion.toBigInteger('+value+')'
        if(t == 'java.lang.Long') return 'com.gratex.bl.meta.MetaConversion.toLong('+value+')'
        if(t == 'java.lang.Integer') return 'com.gratex.bl.meta.MetaConversion.toInteger('+value+')'
        if(t == 'java.lang.Short') return 'com.gratex.bl.meta.MetaConversion.toShort('+value+')'
        if(t == 'java.lang.Byte') return 'com.gratex.bl.meta.MetaConversion.toByte('+value+')'
        if(t == 'java.lang.Boolean') return 'com.gratex.bl.meta.MetaConversion.toBoolean('+value+')'
        if(t == 'java.lang.Float') return 'com.gratex.bl.meta.MetaConversion.toFloat('+value+')'
        if(t == 'java.lang.Double') return 'com.gratex.bl.meta.MetaConversion.toDouble('+value+')'
        if(t == 'java.lang.String') return 'com.gratex.bl.meta.MetaConversion.toString('+value+')'

        return "($tpe) com.gratex.bl.meta.MetaConversion.toObject($value, ${tpe}.class)"
    }

    static String template(String pckg, String classNm, Class tpe, Map<String , GetSet> props){

        return """package $pckg;
            
            import com.gratex.bl.meta.IMeta;

            public class $classNm implements IMeta<${typeName(tpe.getName())}> {
                
                @Override
                public String[] properties(${typeName(tpe.getName())} t) {
                    String[] p = new String[]{
                        ${ props.keySet().collect { '"' + it + '"' }.join(', ') }                                        
                    };
                    java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();
                    if(m == null || m.isEmpty()) return p;
                    
                    java.util.ArrayList<String> l = new java.util.ArrayList<String>(m.size());
                    for (java.util.Map.Entry<String, Object> e : m.entrySet()){
                        if(e.getValue() != null) l.add(e.getKey());
                    }
                    String[] w = l.toArray(new String[0]);
                    
                    String[] result = java.util.Arrays.copyOf(p, p.length + w.length);
                    System.arraycopy(w, 0, result, p.length, w.length);
                    return result;                                                                                                    
                }
                
                @Override
                public Object getValue(${typeName(tpe.getName())} t, String property){  
                    Object ret = null;                  
                    switch(property) { ${
            props.entrySet().collect {e ->
                """case "${e.getKey()}" : { 
                                ret = t.${ e.getValue().get.getName() }();
                                break;
                            }"""
            }.join("\n")
        } }         

                    if ( ret != null ) return ret;
                        
                    java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();
                    if(m == null) return null;
                    
                    return m.get(property);
                }

                @Override
                public void setValue(${typeName(tpe.getName())} t, String property, Object value){                     
                    switch(property) { ${
            props.entrySet().collect { e ->
                def t = e.getValue().set.getParameterTypes()[0].getTypeName()

                """ case "${e.getKey()}" : { 
                                    t.${ e.getValue().set.getName() }( ${typeName(t, 'value')} );
                                    return;
                            }"""
            }.join("\n")
        } }     
                    t.setAdditionalProperty(property, value);         
                }
                
                @Override
                public Object replace(${typeName(tpe.getName())} t, String property, Object value){                     
                    switch(property) { ${
            props.entrySet().collect { e ->
                def t = e.getValue().set.getParameterTypes()[0].getTypeName()

                """case "${e.getKey()}" : { 
                                    ${typeName(t)} a = t.${ e.getValue().get.getName() }();
                                    t.${ e.getValue().set.getName() }( ${typeName(t, 'value')} );
                                    return a;
                            }"""
            }.join("\n")
        } }        

                    return t.setAdditionalProperty(property, value);
                }
                                
                @Override
                public boolean replace(${typeName(tpe.getName())} t, String property, Object oldValue, Object newValue){                     
                    switch(property) { ${
            props.entrySet().collect { e ->
                def t = e.getValue().set.getParameterTypes()[0].getTypeName()

                """case "${e.getKey()}" : { 
                                    ${typeName(t)} a = t.${ e.getValue().get.getName() }();
                                    if(java.util.Objects.equals(oldValue, a)){
                                        t.${ e.getValue().set.getName() }( ${typeName(t, 'newValue')} );
                                        return true;
                                    }
                                    return false;
                            }"""
            }.join("\n")
        } }        

                    java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();
                    if(m == null) return false;
                    
                    Object a = m.get(property);
                    if(java.util.Objects.equals(oldValue, a)){
                        m.put(property, newValue);
                        return true;
                    }
                    
                    return false;           
                }
                
                @Override
                public Object putIfAbsent(${typeName(tpe.getName())} t, String property, Object value){                     
                    switch(property) { ${
            props.entrySet().collect { e ->
                def t = e.getValue().set.getParameterTypes()[0].getTypeName()

                """case "${e.getKey()}" : { 
                                    ${typeName(t)} a = t.${ e.getValue().get.getName() }();
                                    if(a == null){
                                        t.${ e.getValue().set.getName() }( ${typeName(t, 'value')} );
                                        return null;
                                    }
                                    return a;
                            }"""
            }.join("\n")
        } }        
                    
                    java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();
                    if(m == null){
                        t.setAdditionalProperty(property, value);
                        return null;                        
                    }
                    
                    Object a = m.get(property);
                    if(a == null){
                        m.put(property, value);
                    }
                                                            
                    return a;           
                }
                                
                @Override
                public Object computeIfAbsent(${typeName(tpe.getName())} t, String property, java.util.function.Function<? super String, ?> mappingFunction){                     
                    switch(property) { ${
            props.entrySet().collect { e ->
                def t = e.getValue().set.getParameterTypes()[0].getTypeName()

                """case "${e.getKey()}" : { 
                                    ${typeName(t)} a = t.${ e.getValue().get.getName() }();
                                    if(a == null){
                                        a = (${typeName(t, 'mappingFunction.apply(property)')});
                                        t.${ e.getValue().set.getName() }( a );
                                    }
                                    return a;
                            }"""
            }.join("\n")
        } }        

                    java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();
                    if(m == null){
                        Object a = mappingFunction.apply(property);
                        t.setAdditionalProperty(property, a);
                        return a;                        
                    }
                    
                    Object a = m.get(property);
                    if(a == null){
                        a = mappingFunction.apply(property);                        
                        m.put(property, a);
                    }
                                                            
                    return a;              
                }
                                                
                @Override
                public Object computeIfPresent(${typeName(tpe.getName())} t, String property, java.util.function.BiFunction<? super String, ? super Object, ?> f){                     
                    switch(property) { ${
            props.entrySet().collect { e ->
                def t = e.getValue().set.getParameterTypes()[0].getTypeName()

                """case "${e.getKey()}" : { 
                                    ${typeName(t)} a = t.${ e.getValue().get.getName() }();
                                    if(a != null){
                                        a = ${typeName(t, 'f.apply(property, a)')};
                                        t.${ e.getValue().set.getName() }( a );
                                    }
                                    return a;
                            }"""
            }.join("\n")
        } }        

                    java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();
                    if(m == null){
                        return null;      
                    }

                    Object a = m.get(property);
                    if(a != null){
                        a = f.apply(property, a);
                        m.put(property, a);
                    }

                    return a;           
                }
                                                                
                @Override
                public Object compute(${typeName(tpe.getName())} t, String property, java.util.function.BiFunction<? super String, ? super Object, ?> f){                     
                    switch(property) { ${
            props.entrySet().collect { e ->
                def t = e.getValue().set.getParameterTypes()[0].getTypeName()

                """case "${e.getKey()}" : { 
                                    ${typeName(t)} a = t.${ e.getValue().get.getName() }();                                    
                                    a = ${typeName(t, 'f.apply(property, a)')};
                                    t.${ e.getValue().set.getName() }( a );                                    
                                    return a;
                            }"""
            }.join("\n")
        } }        

                    
                    Object a = null;
                    
                    java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();                    
                    if(m != null){
                        a = m.get(property);      
                    }
                    
                    a = f.apply(property, a);
                    t.setAdditionalProperty(property, a);
                    
                    return a;           
                }
                                                                                
                @Override
                public Object merge(${typeName(tpe.getName())} t, String property, Object value, java.util.function.BiFunction<? super Object, ? super Object, ?> f){                     
                    switch(property) { ${
            props.entrySet().collect { e ->
                def t = e.getValue().set.getParameterTypes()[0].getTypeName()

                """case "${e.getKey()}" : { 
                                    ${typeName(t)} a = t.${ e.getValue().get.getName() }();                                    
                                    if(a == null){
                                        a = ${typeName(t, 'value')};
                                    }else{ 
                                        a = ${typeName(t, 'f.apply(a, value)')};
                                    }
                                    t.${ e.getValue().set.getName() }( a );                                    
                                    return a;
                            }"""
            }.join("\n")
        } }        
                    
                    Object a = null;
                    
                    java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();                    
                    if(m != null){
                        a = m.get(property);      
                    }
                    
                    if(a == null){
                        a = value;
                    }else{ 
                        a = f.apply(a, value);
                    }
                    
                    t.setAdditionalProperty(property, a);
                    
                    return a;           
                }
                
                @Override
                public int size(${typeName(tpe.getName())} t){
                    int c = 0;
                    ${
            props.entrySet().collect { e ->
                "if( t.${ e.getValue().get.getName() }() != null) c++;"
            }.join("\n")
        }

                    java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();                    
                    if(m != null){
                        for (java.util.Map.Entry<String, Object> e : m.entrySet()){
                            if(e.getValue() != null) c ++;
                        }
                        
                    }

                    return c;
                }    
                                
                @Override
                public boolean isEmpty(${typeName(tpe.getName())} t){                    
                    ${
            props.entrySet().collect { e ->
                "if( t.${ e.getValue().get.getName() }() != null) return false;"
            }.join("\n")
        }

                    java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();                    
                    if(m != null){
                        for (java.util.Map.Entry<String, Object> e : m.entrySet()){
                            if(e.getValue() != null) return false;
                        }
                    }

                    return true;
                }    
                                            
                @Override
                public void clear(${typeName(tpe.getName())} t){                    
                    ${
            props.entrySet().collect { e ->
                "t.${ e.getValue().set.getName() }(null);"
            }.join("\n")
        }
                    
                    java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();                    
                    if(m != null){
                        m.clear();
                    }         
                }    
                                                            
                @Override
                public boolean containsValue(${typeName(tpe.getName())} t, Object val){                    
                    ${
            props.entrySet().collect { e ->
                "if(java.util.Objects.equals(val, t.${ e.getValue().get.getName() }())) return true;"
            }.join("\n")
        }

                    java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();                    
                    if(m != null){
                        return m.containsValue(val);
                    }

                    return false;
                }  
                                                            
                @Override
                public boolean remove(${typeName(tpe.getName())} t, Object val){                   
                    ${
            props.entrySet().collect { e ->
                """if(java.util.Objects.equals(val, t.${ e.getValue().get.getName() }())){
                                t.${ e.getValue().set.getName() }(null);
                                return true;
                            }"""
            }.join("\n")
        }
                    
                    java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();                    
                    if(m != null){
                        String key = null;
                        for(java.util.Map.Entry<String, Object> e : m.entrySet()){
                            if(java.util.Objects.equals(val, e.getValue())){
                                key = e.getKey();                                
                            }
                        }
                        if(key == null){
                            return false;
                        }
                        m.remove(key);
                        return true;
                    }

                    return false;
                }    
                
                @Override
                public void forEach(${typeName(tpe.getName())} t, java.util.function.BiConsumer<? super String, ? super Object> action) {
                    ${
            props.entrySet().collect { e ->
                """{
                                Object tmp = t.${e.getValue().get.getName()}();
                                if( tmp != null){  
                                    action.accept("${e.getKey()}", tmp);
                                }                      
                            }"""
            }.join("\n")
        }

                    java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();                    
                    if(m != null){
                        m.forEach(action);
                    }
                }

                @Override
                public void replaceAll(${typeName(tpe.getName())} t, java.util.function.BiFunction<? super String, ? super Object, ?> function){
                    ${
            props.entrySet().collect { e ->
                def t = e.getValue().set.getParameterTypes()[0].getTypeName()
                """{
                                Object tmp = t.${e.getValue().get.getName()}();
                                if( tmp != null){  
                                    tmp = function.apply("${e.getKey()}", tmp);
                                    t.${e.getValue().set.getName()}((${typeName(t)})tmp);
                                }                           
                            }"""
            }.join("\n")
        }

                    java.util.LinkedHashMap<String, Object> m = t.getAdditionalProperties();                    
                    if(m != null){
                        m.replaceAll(function);
                    }
                }

            }
        """
    }

}
