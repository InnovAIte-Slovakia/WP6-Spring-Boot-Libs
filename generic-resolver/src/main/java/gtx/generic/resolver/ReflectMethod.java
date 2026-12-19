package gtx.generic.resolver;

import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.Arrays;

public class ReflectMethod extends ReflectMember<Method> {

    private final Method m;

    public ReflectMethod(ReflectClass parent, Method m) {
        super(parent);
        this.m = m;
    }

    @Override
    public Method member() {
        return m;
    }

    volatile ReflectClass tpe = null;
    
    public ReflectClass returnType(){
    	if(tpe != null) return tpe;    	
        return tpe = apply(m.getGenericReturnType());
    }

    volatile ReflectClass[] params;

    public ReflectClass[] parameters(){
        if(params != null) return params;
        Type[] par = m.getGenericParameterTypes();
        ReflectClass[] r = new ReflectClass[par.length];
        for(int i = 0; i < r.length; i++) r[i] = apply(par[i]);
        return params = r;
    }

    // eq hash

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = super.hashCode();
        result = prime * result + ((m == null) ? 0 : m.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null) return false;
        if (getClass() != obj.getClass()) return false;

        if (!super.equals(obj)) return false;

        ReflectMethod other = (ReflectMethod) obj;

        if (m == null) {
            if (other.m != null)
                return false;
        } else if (!m.equals(other.m))
            return false;

        if(!returnType().equals(other.returnType())) return false;

        return Arrays.equals(parameters(), other.parameters());
    }

}
