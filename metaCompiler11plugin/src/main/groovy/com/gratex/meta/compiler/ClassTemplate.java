package com.gratex.meta.compiler;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;

public class ClassTemplate {

    Class<?> cls;

    String tmpl;

    String clsNm;

    ClassTemplate(Class<?> cls){
        this.cls = cls;

        HashMap<String ,GetSet> f = new HashMap<>();
        for(Method m : cls.getMethods()){
            if(Modifier.isStatic(m.getModifiers())) continue;
            if(m.getDeclaringClass() == Object.class) continue;
            if(m.getDeclaringClass().getName().equals("com.gratex.bl.object.MapExt")) continue;
            String nm = m.getName();
            if("getMetaClass".equals(nm)) continue;
            if("setMetaClass".equals(nm)) continue;
            if(nm.length() >= 4) {
                String tmp = nm.substring(3, 4).toLowerCase() + nm.substring(4);

                if (nm.startsWith("get") && m.getParameterTypes().length == 0) {
                    GetSet gs = f.getOrDefault(tmp, new GetSet());
                    f.put(tmp, gs);
                    gs.setGet(m); // get = m;
                } else if (nm.startsWith("set") && m.getParameterTypes().length == 1) {
                    GetSet gs = f.getOrDefault(tmp, new GetSet());
                    f.put(tmp, gs);
                    gs.setSet(m); // = m;
                }
            }
        }

        HashMap<String ,GetSet> ff = new HashMap<>(f.size());
        for(Map.Entry<String ,GetSet> e : f.entrySet()){
            if(e.getValue().getGet() != null && e.getValue().getSet() != null){
                ff.put(e.getKey(), e.getValue());
            }
        }

        String jNm = cls.getName();
        int di = jNm.lastIndexOf(".")+1;

        String nm = jNm.substring(di);
        nm = nm.replace("$", "_")+"_meta";

        clsNm = jNm.substring(0, di)+nm;
        tmpl = MetaTemplate.template(cls.getPackageName() ,nm, cls, ff);

    }

    public JavaSourceFromString source(){
        return new JavaSourceFromString(clsNm, tmpl);
    }

}
