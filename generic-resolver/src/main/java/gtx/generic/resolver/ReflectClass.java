package gtx.generic.resolver;

import java.lang.reflect.*;
import java.util.*;

//import java.lang.reflect.Modifier;

public class ReflectClass extends AbstractReflect{
	
	private final Class<?> cls;
    private final ReflectClass[] genArgs;

    private Map<String, ReflectClass> gen(){
        Map<String, ReflectClass> generics = new LinkedHashMap<>();
        if(genArgs == null) return generics;
        TypeVariable<?>[] vt = cls.getTypeParameters();
        for(int i = 0; i < Math.min(vt.length, genArgs.length); i++) generics.put(vt[i].getName(), genArgs[i]);
        return generics;
    }

	public ReflectClass(Class<?> c){
		this(c, new ReflectClass[0]);
	}
	
	public ReflectClass(Class<?> c, ReflectClass[] genArgs){
		this.cls = c;
        this.genArgs = genArgs.length == 0 ? null : genArgs;
	}
	
	public ReflectFiled field(String nm){
		Field[] fs = cls.getDeclaredFields();
		Field f = null;		
		for(Field m : fs) if(nm.equals(m.getName())){ // (m.getModifiers() & modifiers) != 0 && 
			f = m;
			break;
		}
		if(f == null) return null;
		
		return new ReflectFiled(this, f);				
	}
	
	public ReflectMethod method(String nm, int argCount){
		Method[] ms = cls.getDeclaredMethods();
		Method f = null;
		for(Method m : ms) if(nm.equals(m.getName()) && (argCount == -1 || argCount == m.getParameterTypes().length ) ){ // (m.getModifiers() & modifiers) != 0 &&
			f = m;
			break;
		}
		if(f == null) return null;
		
		return new ReflectMethod(this, f);		
	}
	
	public boolean hasGenerics() {
		return !gen().isEmpty();
	}
	
	public ReflectClass[] generics(){
		return gen().values().toArray(new ReflectClass[0]);
	}
	
	public Class<?> raw(){
		return cls;
	}

	@Override
	protected ReflectClass resolve(String nm) {
		return gen().get(nm);
	}
	
	public ReflectClass superclass(){
		Type t = cls.getGenericSuperclass();
		if(t == null) return null;
		return apply(t);
	}
	
	public ReflectClass[] interfaces(){
		Type[] ts = cls.getGenericInterfaces();
		ReflectClass[] r = new ReflectClass[ts.length];
		for(int i = 0;i < ts.length; i++) r[i] = apply(ts[i]);
		return r;
	}
	
	// lookup
	
//	public ReflectContructor[] constructors(){
//		return constructors(Modifier.PUBLIC);
//	}
	
	public ReflectContructor[] constructors(){
		Constructor<?>[] fs = cls.getDeclaredConstructors();
		ArrayList<ReflectContructor> r = new ArrayList<>();
		for(Constructor<?> f : fs) r.add(new ReflectContructor(this, f));
		return r.toArray(new ReflectContructor[r.size()]);
	}
	
	// field / method
	
//	public ReflectMember<?>[] members(){
//		return members(Modifier.PUBLIC);
//	}
	
	public ReflectMember<?>[] members(int argcount){
		ReflectFiled[] f = fields(); 
		ReflectMethod[] m = methods(argcount);
		ArrayList<ReflectMember<?>> l = new ArrayList<>(f.length + m.length);
		l.addAll(Arrays.asList(f));
		l.addAll(Arrays.asList(m));
		return l.toArray(new ReflectMember[l.size()] );
	}
	
//	public ReflectFiled[] fields(){
//		return fields(Modifier.PUBLIC);
//	}
	
	public ReflectFiled[] fields(){
		Field[] fs = cls.getDeclaredFields();
		ArrayList<ReflectFiled> r = new ArrayList<>();
		for(Field f : fs) r.add(new ReflectFiled(this, f)); //  if((f.getModifiers() & modifiers) != 0) 
		return r.toArray(new ReflectFiled[r.size()]);
	}
	
//	public ReflectMethod[] methods(){
//		return methods(Modifier.PUBLIC);
//	}
	
	public ReflectMethod[] methods(int argcount){
		Method[] fs = cls.getDeclaredMethods();
		ArrayList<ReflectMethod> r = new ArrayList<>();
		for(Method f : fs) if(argcount == -1 || f.getParameterTypes().length == argcount) r.add(new ReflectMethod(this, f));		
		return r.toArray(new ReflectMethod[r.size()]);
	}
	
	// recursive lookup 
	
//	public ReflectMember<?>[] findMembers(){
//		return findMembers(Modifier.PUBLIC);
//	}
	
	public ReflectMember<?>[] findMembers(int argcount){
		ReflectFiled[] f = findFields(); 
		ReflectMethod[] m = findMethods(argcount);
		ArrayList<ReflectMember<?>> l = new ArrayList<>(f.length + m.length);
		l.addAll(Arrays.asList(f));
		l.addAll(Arrays.asList(m));
		return l.toArray(new ReflectMember[l.size()] );
	}
	
//	public ReflectFiled[] findFields(){
//		return findFields(Modifier.PUBLIC);
//	}
	
	public ReflectFiled[] findFields(){
		ArrayList<ReflectFiled> l = new ArrayList<>();
		findFields(l);
		return l.toArray(new ReflectFiled[l.size()]); 
	}
	
	private void findFields(ArrayList<ReflectFiled> l){
		l.addAll(Arrays.asList(fields()));
		
		ReflectClass s = superclass();
		if(s != null) s.findFields(l);
		
		for(ReflectClass i : interfaces()) i.findFields(l);			
	}
	
//	public ReflectMethod[] findMethods(){
//		return findMethods(Modifier.PUBLIC);
//	}
	
	public ReflectMethod[] findMethods(int argcount){
		ArrayList<ReflectMethod> l = new ArrayList<>();
		findMethods(l, argcount);
		return l.toArray(new ReflectMethod[l.size()]); 
	}
	
	private void findMethods(ArrayList<ReflectMethod> l, int argcount){
		l.addAll(Arrays.asList(methods(argcount)));
		
		ReflectClass s = superclass();
		if(s != null) s.findMethods(l, argcount);
		
		for(ReflectClass i : interfaces()) i.findMethods(l, argcount);
	}
	
	// find one
	
	public ReflectFiled findField(String nm){
		{
			ReflectFiled f = field(nm);
			if(f != null) return f;
		}{
			ReflectClass s = superclass();
			if(s != null){
				ReflectFiled f = s.findField(nm);
				if(f != null) return f;
			}
		}{
			for(ReflectClass i : interfaces()){
				ReflectFiled f = i.findField(nm);
				if(f != null) return f;
			}
		}
		return null;
	}
	
	public ReflectMethod findMethod(String nm, int argCount){
		{
			ReflectMethod f = method(nm, argCount);
			if(f != null) return f;
		}{
			ReflectClass s = superclass();
			if(s != null){
				ReflectMethod f = s.findMethod(nm, argCount);
				if(f != null) return f;
			}
		}{
			for(ReflectClass i : interfaces()){
				ReflectMethod f = i.findMethod(nm, argCount);
				if(f != null) return f;
			}
		}
		return null;
	}

	// defaults
	
//	public ReflectFiled field(String nm){
//		return field(Modifier.PUBLIC, nm);
//	}
//	
//	public ReflectMethod method(String nm){
//		return method(Modifier.PUBLIC, nm);
//	}
//	
//	public ReflectFiled findField(String nm){
//		return findField(Modifier.PUBLIC, nm);
//	}
//	
//	public ReflectMethod findMethod(String nm){
//		return findMethod(Modifier.PUBLIC, nm);
//	}

	// eq hash


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        ReflectClass that = (ReflectClass) o;

        if (!Objects.equals(cls, that.cls)) return false;
        // Probably incorrect - comparing Object[] arrays with Arrays.equals
        return Arrays.equals(genArgs, that.genArgs);
    }

    @Override
    public int hashCode() {
        int result = cls != null ? cls.hashCode() : 0;
        result = 31 * result + Arrays.hashCode(genArgs);
        return result;
    }
    
}
