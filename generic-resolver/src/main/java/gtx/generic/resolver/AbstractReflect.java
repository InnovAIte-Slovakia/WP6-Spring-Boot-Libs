package gtx.generic.resolver;

import java.lang.reflect.AnnotatedType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.util.ArrayList;
import java.util.List;

abstract class AbstractReflect {

	protected abstract ReflectClass resolve(String nm);

	protected ReflectClass[] resolve(Type[] tt){
		return resolve(tt, new ArrayList<Type>(0));
	}

	protected ReflectClass[] resolve(Type[] tt, List<Type> stack){
		ReflectClass[] r = new ReflectClass[tt.length];
		for(int i = 0; i < tt.length; i++) r[i] = apply(tt[i], stack);
		return r;
	}

	protected ReflectClass apply(Type t){
		return apply(t, new ArrayList<>(0));
	}

	protected ReflectClass apply(Type t, List<Type> stack){

		if(t instanceof ParameterizedType pt){
            Type rt = pt.getRawType();

			ReflectClass[] genArgs = resolve(pt.getActualTypeArguments(), stack);

			if(rt instanceof Class<?>){
				return new ReflectClass((Class<?>)rt, genArgs);
			}
		}else if(t instanceof TypeVariable<?> tv){
            ReflectClass tmp = resolve(tv.getName());
			if(tmp == null){
				AnnotatedType[] at = tv.getAnnotatedBounds();
				if(at != null){
					for(AnnotatedType a : at){
						if(!stack.contains(a.getType())) {
							ArrayList<Type> ns = new ArrayList<>(stack.size() + 1);
							ns.addAll(stack);
							ns.add(a.getType());
							ReflectClass x = apply(a.getType(), ns);
							if(x != null){
								tmp = x;
								break;
							}
						}
					}
				}
			}
			return tmp;
		}else if(t instanceof Class<?>){
			return new ReflectClass((Class<?>)t);
		}

		return null;
	}

}
