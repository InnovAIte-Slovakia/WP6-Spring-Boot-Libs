package gtx.generic.resolver;

import java.lang.reflect.Field;

public class ReflectFiled extends ReflectMember<Field> {

    private final Field f;

    public ReflectFiled(ReflectClass parent, Field f) {
        super(parent);
        this.f = f;
    }

    @Override
    public Field member(){
        return f;
    }

    volatile ReflectClass tpe = null;
    
    public ReflectClass type(){
    	if(tpe != null) return tpe;
        return tpe = apply(f.getGenericType());
    }

    // eq hash

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = super.hashCode();
        result = prime * result + ((f == null) ? 0 : f.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null) return false;
        if (getClass() != obj.getClass()) return false;

        if (!super.equals(obj)) return false;

        ReflectFiled other = (ReflectFiled) obj;
        if (f == null) {
            if (other.f != null)
                return false;
        } else if (!f.equals(other.f))
            return false;

        return type().equals(other.type());
    }

}
