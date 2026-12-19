package tst;

import java.util.List;

public class SimpleGeneric<T> {

	public SimpleGeneric<List<T>> abc;
	
	public T fld;
	
	public List<T> lst;
	
	public int i;
	
	public T get(){ return null; }
	
	public List<T> list(){ return null; }
	
	public void smpl(T t){}
	
	public void gen(List<T> t){}
}
