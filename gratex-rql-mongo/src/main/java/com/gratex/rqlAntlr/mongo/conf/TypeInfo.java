package com.gratex.rqlAntlr.mongo.conf;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.JavaType;
import com.google.common.collect.ArrayListMultimap;
import com.gratex.rqlAntlr.mongo.spring.RqlMongoConfigurationSupport;

import gtx.generic.resolver.ReflectClass;
import gtx.generic.resolver.ReflectFiled;
import gtx.generic.resolver.ReflectMember;
import gtx.generic.resolver.ReflectMethod;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class TypeInfo {
    private static final Object lock = new Object();

	private static final FieldInfo NULL = new FieldInfo(null, null, null); // null, null, null, null
	
	private final ReflectClass tpe;
	// @JsonAnyGetter
	private final FieldInfo def;

	public ReflectClass reflectClass(){
		return tpe;
	}

	private static final ConcurrentHashMap<ReflectClass, TypeInfo> tiCache = new ConcurrentHashMap<>();

	static TypeInfo getTiIf(ReflectClass f){
		if(f == null) return null;
        return tiCache.get(f);
	}

	private static final ConcurrentHashMap<ReflectMember<?>, FieldInfo> cached = new ConcurrentHashMap<>();

	static void putIf(ReflectMember<?> f, FieldInfo fi) {
		cached.put(f, fi);
	}

	static FieldInfo getIf(ReflectMember<?> f){
		if(f == null) return null;
        return cached.get(f);
	}

	private ReflectMember<?> anyGetter;

	private ReflectMember<?> anySetter;

	public Method anyGetter(){
		return anyGetter == null ? null : (Method)anyGetter.member();
	}

	public Method anySetter(){
		return anySetter == null ? null : (Method)anySetter.member();
	}

	public TypeInfo(ReflectClass c){
		if(c != null) {
			tiCache.put(c, this);
	}

		this.tpe = c;
		
		FieldInfo d = null;
		if(c != null){
			ReflectMember<?>[] m = c.findMembers(0);
			
			for(ReflectMember<?> f : m){
				JsonAnySetter as = f.member().getAnnotation(JsonAnySetter.class);
				if(as != null) anySetter = f;

				JsonAnyGetter g = f.member().getAnnotation(JsonAnyGetter.class);
				if(g != null){
					anyGetter = f;

					d = getIf(f);
					if(d != null) break;

					if(f instanceof ReflectFiled rf){
                        List<ReflectClass> path = new ArrayList<>(0);
						
						ReflectClass rt = rf.type(); // pre <T> T some() je null
						if(rt != null){
							rt = typeClass(rt, path);
							TypeInfo ti = getTiIf(rt);
							d = new FieldInfo( ti != null ? ti : new TypeInfo(rt) , f, path);
						}
					}else if(f instanceof ReflectMethod rm){
                        List<ReflectClass> path = new ArrayList<>(0);
						
						ReflectClass rt = rm.returnType(); // pre <T> T some() je null
						if(rt != null){
							rt = typeClass(rt, path);
							TypeInfo ti = getTiIf(rt);
							d = new FieldInfo( ti != null ? ti : new TypeInfo(rt) , f, path);
						}
					}

					putIf(f, d);

					break;
				}
			}
						
			if(d != null) for(ReflectMember<?> f : m){ // init, aby cache fungovala
				if(f instanceof ReflectFiled rf){
                    List<ReflectClass> path = new ArrayList<>(0);
					
					ReflectClass rt = rf.type(); // pre <T> T some() je null
					if(rt != null){
						rt = typeClass(rt, path);
						TypeInfo ti = getTiIf(rt);

						FieldInfo nf = getIf(f);
                        if(nf == null) {
                        	nf = new FieldInfo(ti != null ? ti : new TypeInfo(rt), rf, path);
                        	putIf(f, nf);
                        }

                        add(rf.member().getName(), nf);
					}
				}else if(f instanceof ReflectMethod rm){
                    if(rm.member().getParameterTypes().length == 0){
						
						String nm = rm.member().getName();
						if(nm.startsWith("get") && nm.length() > 3){
							nm = nm.substring(3, 4).toLowerCase()+nm.substring(4);
						}else if(nm.startsWith("is") && nm.length() > 2){
							nm = nm.substring(2, 3).toLowerCase()+nm.substring(3);
						}
						List<ReflectClass> path = new ArrayList<>(0);
						
						ReflectClass rt = rm.returnType(); // pre <T> T some() je null
						if(rt != null){
							rt = typeClass(rt, path);
							TypeInfo ti = getTiIf(rt);

							FieldInfo nf = getIf(f);
							if(nf == null) {
								nf = new FieldInfo(ti != null ? ti : new TypeInfo(rt), rm, path);
								putIf(f, nf);
							}

							add(nm, nf);
						}
						
					}
				}
			}
		}
		
		def = d;
	}

	public void add(String nm, FieldInfo nf){
		if(prop == null) prop = new ConcurrentHashMap<>();
		
		FieldInfo of = prop.get(nm);
		if(of != null){
			Class co = of.typeClass();  // Clb
			Class cn = nf.typeClass();  // Cla

			// Clb extends Cla
//			System.out.println(Clb.class.isAssignableFrom(Cla.class)); // false
//			System.out.println(Cla.class.isAssignableFrom(Clb.class)); // true

			if(co != null && cn != null){
				if(co.isAssignableFrom(cn) && !cn.isAssignableFrom(co)){
					// Cla
					nf.add(of);
				}else if(!co.isAssignableFrom(cn) && cn.isAssignableFrom(co)){
					// Clb
					of.add(nf);
					nf = of;
				}else{
					nf.add(of);
				}
			}else if(cn == null){
				of.add(nf);
				nf = of;
			}else{
				nf.add(of);
			}
		}
		prop.put(nm, nf);
	}

	public <T extends Annotation> T getAnnotation(Class<T> annotationClass) {
		if(def == null) return null;		
		return def.getAnnotation(annotationClass);
	}

	public <T extends Annotation> T getClassAnnotation(Class<T> annotationClass) {
		Class<?> c = rawClass();
		if(c == null) return null;
		return getClassAnnotation(c, annotationClass);
	}

	private <T extends Annotation> T getClassAnnotation(Class<?> c, Class<T> annotationClass) {
		T a = c.getAnnotation(annotationClass);
		if(a != null) return a;
		c = c.getSuperclass();
		if(c == null || Object.class.equals(c)) return null;
		return getClassAnnotation(c, annotationClass);
	}

	public Class<?> rawClass() {
		if(tpe == null) return null;
		return tpe.raw();
	}
	
	private Class<?> tc = null;
	
	public synchronized Class<?> typeClass(){
		if(tc != null) return tc;		
		if(tpe == null || tpe.raw() == null) return null;
		
		if(Map.class.isAssignableFrom(tpe.raw())){ 
			ReflectClass[] tmp = tpe.generics();
			if(tmp.length == 2) tc = tmp[1].raw();
		}else if(Collection.class.isAssignableFrom(tpe.raw())){
			ReflectClass[] tmp = tpe.generics();
			if(tmp.length == 1) tc = tmp[0].raw();
		}

		if(tc == null) tc = tpe.raw();
				
		return tc;
	}

	protected FieldInfo dynType(FieldInfo fi, String k){
		if(fi != null){
			JsonAnyGetter ga = fi.getAnnotation(JsonAnyGetter.class);
			if(ga == null) return fi;
		}

		JavaType jt = tpe == null || tpe.raw() == null ? null : RqlMongoConfigurationSupport.SUPPORT().getPropertyType(tpe.raw(), k);
		if(jt != null) return new FieldInfo( TypeInfoCache.get(jt.getRawClass()), null, null );

		return fi;
	}

	public FieldInfo path(String k) {
		if(k == null) return null;
		return dynType( path( Arrays.asList(k.split("\\."))), k);
	}
	
	public FieldInfo path(Iterable<String> k) {
		if(k == null) return null;
		TypeInfo a = this;
		FieldInfo b = null;
		for(String s : k){
			b = a.property(s);
			if(b == null) return null;
			a = b.typeInfo();
			if(a == null) return null;
		}
		return b;
	}
	
	public TypeInfo propertyTypeInfo(String k) {
		FieldInfo tmp = property(k); //path(k);
		if(tmp == null) return null;
		return tmp.typeInfo();
	}

	public synchronized ReflectClass typeClass(ReflectClass c, List<ReflectClass> path){
		if(Map.class.isAssignableFrom(c.raw())){
			ReflectClass[] tmp = c.generics();
			if(tmp.length == 2){
				path.add(c);
				return tmp[1];
			}
		}else if(Collection.class.isAssignableFrom(c.raw())){
			ReflectClass[] tmp = c.generics();
			if(tmp.length == 1){
				path.add(c);
				return tmp[0];
			}
		}
		
		return c;
	}
	
	private FieldInfo create(ReflectClass c, String p){
		{
			ReflectFiled f = c.findField(p);
			if(f != null){
				FieldInfo x = getIf(f);
				if(x != null) return x;

				List<ReflectClass> path = new ArrayList<>(0);
				ReflectClass rc = typeClass(f.type(), path);
				TypeInfo ti = getTiIf(rc);
				x = new FieldInfo(ti != null ? ti : new TypeInfo(rc), f, path);
				putIf(f, x);
				return x;
			}
		}{
			ReflectMethod f = c.findMethod(p, 0);
			FieldInfo x = getIf(f);
			if(x != null) return x;

			if(f == null) f = c.findMethod("get"+p.substring(0, 1).toUpperCase()+p.substring(1), 0);
			if(f == null) f = c.findMethod("is"+p.substring(0, 1).toUpperCase()+p.substring(1), 0);
			if(f != null){
				List<ReflectClass> path = new ArrayList<>(0);

				ReflectClass rc = typeClass(f.returnType(), path);
				TypeInfo ti = getTiIf(rc);

				x = new FieldInfo(ti != null ? ti : new TypeInfo(rc), f, path);

				putIf(f, x);
				return x;
			}
		}		
		return null;
	}
	
	private volatile ConcurrentHashMap<String, FieldInfo> prop = null; // new ConcurrentHashMap<>();
	
	public FieldInfo property(String k) {
		Class<?> tc = typeClass();
		if(tc == null || Collection.class.isAssignableFrom(tc) || Map.class.isAssignableFrom(tc)) return dynType(null, k);

        ConcurrentHashMap<String, FieldInfo> px = prop;

		FieldInfo t = px == null ? null : px.get(k);
		if(t == null && def != null) return dynType(def, k);
		
		if(t == NULL) return dynType(null, k);
		
		synchronized (lock) {
			if(t == null){ // create
				t = create(tpe, k);
				
				if(t == null){
					JsonTypeInfo i = tpe.raw().getAnnotation(JsonTypeInfo.class);
					if(i != null){
						ArrayListMultimap<String, Class<?>> m = TypeInfoCache.typesWithNames();
						for(Class<?> c : m.values()) if(tpe.raw().isAssignableFrom(c)) {
							t = create(new ReflectClass(c), k);
							if(t != null) break;
						}
						
					}
				}

				if(prop == null) prop = new ConcurrentHashMap<>();
				if(t == null) prop.put(k, NULL);
				else prop.put(k, t);
				
			}			
		}
		
	//	System.out.println(""+tpe.raw()+"=>"+k+"->"+(t == null ? "" :t.typeClass()));
		
		return dynType(t, k);
	}

	volatile String jtip = null;
	
	public String getTpeProp() {
		if(jtip == null){
			JsonTypeInfo a = tpe == null || tpe.raw() == null ? null : tpe.raw().getAnnotation(JsonTypeInfo.class);
			if(a == null) jtip = "_type";
			else{
				String prop = a.property();
				jtip = prop == null || prop.isEmpty() ? "_type" : prop;
			}
		}
		
		return jtip;
	}
	
}
