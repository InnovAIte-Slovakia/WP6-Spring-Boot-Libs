package com.gratex.rqlAntlr.xpath.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.HashSet;
import java.util.Set;

public class Convert {

	private final static Set<Class<?>> convert = new HashSet<>();
	static{
		convert.add(String.class); 
		convert.add(Boolean.class); 
		convert.add(Character.class);
		convert.add(Integer.class); 
		convert.add(Double.class); 
		convert.add(Short.class); 
		convert.add(Byte.class); 
		convert.add(Long.class); 
		convert.add(Float.class);  
		convert.add(Number.class); 
		convert.add(BigInteger.class); 
		convert.add(BigDecimal.class); 		
	}

	public static Object convert(Object o, Class<?> t){
		if(o != null ){
			if(t.equals(o.getClass())) {
				return o;
			}
			if(convert.contains(t)){
				try {
					if (Long.class.equals(t) && !Long.class.equals(o.getClass())) {
						return Long.parseLong(o.toString());
					}
					if (Integer.class.equals(t) && !Integer.class.equals(o.getClass())) {
						return Integer.parseInt(o.toString());
					}
					if (Boolean.class.equals(t) && !Boolean.class.equals(o.getClass())) {
						return Boolean.parseBoolean(o.toString());
					}
					if (Short.class.equals(t) && !Short.class.equals(o.getClass())) {
						return Short.parseShort(o.toString());
					}
					if (Byte.class.equals(t) && !Byte.class.equals(o.getClass())) {
						return Byte.parseByte(o.toString());
					}
					if (Float.class.equals(t) && !Float.class.equals(o.getClass())) {
						return Float.parseFloat(o.toString());
					}
					if (Double.class.equals(t) && !Double.class.equals(o.getClass())) {
						return Double.parseDouble(o.toString());
					}
					if (BigInteger.class.equals(t) && !BigInteger.class.equals(o.getClass())) {
						return new BigInteger(o.toString());
					}
					if (String.class.equals(t) && !String.class.equals(o.getClass())) {
						return o.toString();
					}
					if (BigDecimal.class.equals(t) && !BigDecimal.class.equals(o.getClass())) {
						return new BigDecimal(o.toString());
					}
				}catch (NumberFormatException exc){}
			}
		}
		return o;
	}
	
}
