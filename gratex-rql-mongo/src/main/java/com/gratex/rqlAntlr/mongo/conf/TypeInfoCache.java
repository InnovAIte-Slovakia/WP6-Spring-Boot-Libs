package com.gratex.rqlAntlr.mongo.conf;

import com.fasterxml.jackson.annotation.JsonTypeName;
import com.google.common.collect.ArrayListMultimap;
import com.gratex.rqlAntlr.mongo.spring.RqlMongoConfigurationSupport;
import gtx.generic.resolver.ReflectClass;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class TypeInfoCache{
	private static final TypeInfo NULL = new TypeInfo(null);
	
	private static final ConcurrentHashMap<Class<?>, TypeInfo> infos = new ConcurrentHashMap<>();
	private static final Set<String> classNonFound = Collections.synchronizedSet(new HashSet<String>());
	
	public static TypeInfo get(String className) {
		if(classNonFound.contains(className)) return null;
		try {
			return get(TypeInfo.class.getClassLoader().loadClass(className));
		} catch (ClassNotFoundException e) {
			classNonFound.add(className.intern());
			return null;
		}
	}
	
	public static TypeInfo get(Class<?> root) {
		TypeInfo t = infos.get(root);

		if(t == null){
            synchronized(lock) {
                t = infos.get(root);
                if(t == null) {
                    t = new TypeInfo(new ReflectClass(root));
                    infos.put(root, t);
                }
            }
		}

		return t;
	}
	
	private static final ConcurrentHashMap<ClassType, TypeInfo> classes = new ConcurrentHashMap<>();
	
	public static TypeInfo get(String className, TypeInfo act, String type){
		if(className != null) {
			TypeInfo i = get(className);
			if(i != null) return i;
		}

		if(act != null && type != null && !type.isEmpty() ){
			ClassType k = new ClassType(act.typeClass(), type);
			TypeInfo tmp = classes.get(k);
			if(tmp == NULL) return act;
			if(tmp != null) return tmp;

            synchronized(lock) {
                tmp = classes.get(k);
                if(tmp == NULL) return act;
                if(tmp != null) return tmp;

                List<Class<?>> l = typesWithNames().get(type);
                if (l != null) for (Class<?> nt : l) if (act.typeClass() != null && act.typeClass().isAssignableFrom(nt)) {
                    tmp = get(nt);
                    classes.put(k, tmp);
                    return tmp;
                }

                classes.put(k, NULL);
            }
		}

		return act;
	}
	
	// JsonTypeName 
	
	private static final Object lock = new Object();
	private static volatile ArrayListMultimap<String, Class<?>> typesWithNames = null;
	
	public static ArrayListMultimap<String, Class<?>> typesWithNames(){
		if(typesWithNames == null){
			synchronized(lock) {
				if(typesWithNames == null){
					typesWithNames = ArrayListMultimap.create();
					ITypeNameScanner s = RqlMongoConfigurationSupport.SUPPORT().getTypeNameScanner();
					if(s != null) for(Class<?> nt : s.typesWithNames()){
						JsonTypeName a = nt.getAnnotation(JsonTypeName.class);
						if(a != null){
//							System.out.println(a.value());
							typesWithNames.put(a.value(), nt);
						}
					}						
				}
			}				
		}
		return typesWithNames;
	}
	
}
