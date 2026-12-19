package com.gratex.rqlAntlr.mongo.conf;


public class ClassType {
	
	private final Class<?> a;
	private final String b;
	
	public ClassType(Class<?> a, String b) {
		this.a = a;
		this.b = b.intern();
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((a == null) ? 0 : a.hashCode());
		result = prime * result + ((b == null) ? 0 : b.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) return true;
		if (obj == null) return false;
		
		if (getClass() != obj.getClass()) return false;
		
		ClassType other = (ClassType) obj;
		if (a == null) {
			if (other.a != null) return false;
		} else if (!a.equals(other.a)) return false;
		
		if (b == null) {
            return other.b == null;
		} else return b.equals(other.b);
    }
}
