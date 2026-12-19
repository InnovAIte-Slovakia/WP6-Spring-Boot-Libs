package gtx.generic.resolver;

import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Member;

public abstract class ReflectMember<T extends Member & AnnotatedElement> extends AbstractReflect{

	protected final ReflectClass parent;
	
	public ReflectClass declaringClass() { return parent; }

	public ReflectMember(ReflectClass parent) {
		this.parent = parent;
	}

	@Override
	protected ReflectClass resolve(String nm) {
		return parent.resolve(nm);
	}

	public abstract T member();
	
	// eq hash
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((parent == null) ? 0 : parent.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (!(obj instanceof ReflectMember<?> other))
			return false;
        if (parent == null) {
            return other.parent == null;
		} else return parent.equals(other.parent);
    }
	
}
