package gtx.generic.resolver;

import java.lang.reflect.Constructor;
import java.lang.reflect.Type;
import java.util.Arrays;

public class ReflectContructor extends ReflectMember<Constructor<?>> {

    private final Constructor<?> c;

    public ReflectContructor(ReflectClass parent, Constructor<?> c) {
        super(parent);
        this.c = c;
    }

    @Override
    public Constructor<?> member() {
        return c;
    }

    volatile ReflectClass[] params;

    public ReflectClass[] parameters(){
        if(params != null) return params;

        Type[] par = c.getGenericParameterTypes();
        ReflectClass[] r = new ReflectClass[par.length];
        for(int i = 0; i < r.length; i++) r[i] = apply(par[i]);
        return params = r;
    }

    // eq hash

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = super.hashCode();
        result = prime * result + ((c == null) ? 0 : c.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!super.equals(obj)) return false;
        if (getClass() != obj.getClass()) return false;

        if (!super.equals(obj)) return false;

        ReflectContructor other = (ReflectContructor) obj;
        if (c == null) {
            if (other.c != null)
                return false;
        } else if (!c.equals(other.c))
            return false;

        return Arrays.equals(parameters(), other.parameters());
    }

}
