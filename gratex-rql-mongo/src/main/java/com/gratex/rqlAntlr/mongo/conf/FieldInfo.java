package com.gratex.rqlAntlr.mongo.conf;

import gtx.generic.resolver.ReflectClass;
import gtx.generic.resolver.ReflectMember;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Field;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FieldInfo {

	private final TypeInfo typeInfo;
	public TypeInfo typeInfo(){ return typeInfo; }

	private final ReflectMember<?> member;

	private final List<ReflectClass> path;

	public List<ReflectClass> path() { return path; }

	public FieldInfo(TypeInfo typeInfo, ReflectMember<?> member, List<ReflectClass> path){
		this.typeInfo = typeInfo;
		this.member = member;
		this.path = path == null || path.isEmpty() ? null : path;
	}

	private final static Annotation NULL = new Annotation() {
		@Override public Class<? extends Annotation> annotationType() { return null; }
	};

    private final static Member NULLe = new Member(){
        @Override public Class<?> getDeclaringClass() { return null; }
        @Override public String getName() { return null; }
        @Override public int getModifiers() { return 0; }
        @Override public boolean isSynthetic() { return false; }
    };

	private Map<Class<?>, Annotation> cm = null; // new ConcurrentHashMap<>();
	private Map<Class<?>, Member> cem = null; // new ConcurrentHashMap<>();

    public ReflectMember<?> getMember() {
        return member;
    }

	public Class<?> getDeclaringClass(){
		if(member == null) return null;
		return member.declaringClass().raw();
	}

    private List<FieldInfo> othrs = null;
    public void add(FieldInfo f){
        synchronized (this){
            if(othrs == null) othrs = new ArrayList<>(1);
            else {
                for (FieldInfo a : othrs) {
                    if (a.member.member().equals(f.member.member())) return;
                }
            }

            othrs.add(f);
        }
    }

	public <T extends Annotation> T getAnnotation(Class<T> annotationClass) {
    	return getAnnotation(annotationClass, new ArrayList<FieldInfo>());
    }

	private <T extends Annotation> T getAnnotation(Class<T> annotationClass, List<FieldInfo> scaned) {
        synchronized (this) {
            scaned.add(this);

            if(cm == null) cm = new HashMap<>();

            Annotation a = cm.get(annotationClass);
            if (a == NULL) return null;

            if (a == null) {
                if (member == null) return null;
                AnnotatedElement m = member.member();

                a = m.getAnnotation(annotationClass);

                if (a == null && m instanceof Method) {
                    String nm = ((Method) m).getName();
                    if (nm.startsWith("get") && nm.length() > 3) {
                        nm = nm.substring(3, 4).toLowerCase() + nm.substring(4);

                        try {
                            Field f = ((Method) m).getDeclaringClass().getDeclaredField(nm);
                            a = f.getAnnotation(annotationClass);
                        } catch (NoSuchFieldException e) {
                        }
                    }
                }

                if (a == null) { // search others
                    synchronized (this) {
                        if (othrs != null) for (FieldInfo f : othrs) {
                        	if(!scaned.contains(f)) {
                        		a = f.getAnnotation(annotationClass, scaned);
                            if (a != null) break;
                        }
                    }
                }
                }

                if (a == null) cm.put(annotationClass, NULL);
                else cm.put(annotationClass, a);
            }

            return (T) a;
        }
	}

    public Member getAnnotatedElement(Class<? extends Annotation> annotationClass) {
        return getAnnotatedElement(annotationClass, new ArrayList<FieldInfo>());
    }

    public Member getAnnotatedElement(Class<? extends Annotation> annotationClass, List<FieldInfo> scaned) {
        synchronized (this) {
            scaned.add(this);

            if(cem == null) cem = new HashMap<>();

            Member am = cem.get(annotationClass);
            if (am == NULLe) return null;

            if (am == null) {
                if (member == null) return null;
                AnnotatedElement m = member.member();

                Annotation ax = m.getAnnotation(annotationClass);

                if (ax != null) am = (Member) m;
                else if (m instanceof Method) {
                    String nm = ((Method) m).getName();
                    if (nm.startsWith("get") && nm.length() > 3) {
                        nm = nm.substring(3, 4).toLowerCase() + nm.substring(4);

                        try {
                            Field f = ((Method) m).getDeclaringClass().getDeclaredField(nm);
                            ax = f.getAnnotation(annotationClass);
                            if (ax != null) am = f;
                        } catch (NoSuchFieldException e) {
                        }
                    }
                }

                if (ax == null) { // search others
                    synchronized (this) {
                        if (othrs != null) for (FieldInfo f : othrs) {
                            if(!scaned.contains(f)) {
                                am = f.getAnnotatedElement(annotationClass, scaned);
                            if (am != null) break;
                        }
                    }
                }
                }

                if (am == null) cem.put(annotationClass, NULLe);
                else cem.put(annotationClass, am);
            }

            return am;
        }
    }

	public Class<?> memberClass() {
		if(member == null) return null;
		Member m = member.member();
		if(m instanceof Field) return ((Field)m).getType();
		if(m instanceof Method) return ((Method)m).getReturnType();

		throw new RuntimeException("unknow type "+m);
	}

	public Class<?> typeClass() {
		if(typeInfo != null) return typeInfo.typeClass();
		return null;
	}

	public Class<?> rawClass() {
		if(typeInfo != null) return typeInfo.rawClass();
		return null;
	}

}
