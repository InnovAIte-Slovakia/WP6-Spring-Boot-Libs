package com.gratex.bl.events.jmx.beans;

import javax.management.*;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public abstract class ReflectMBean implements DynamicMBean {

    private final HashMap<String, Method> attrs = new HashMap<>();
    private final HashMap<String, Method> invokes = new HashMap<>();

    public ReflectMBean(){
        for(Method m : this.getClass().getMethods()){
            if(m.getAnnotation(BeanAttribute.class) != null) attrs.put(m.getName(), m);
            if(m.getAnnotation(BeanInvoke.class) != null) invokes.put(m.getName(), m);
        }
    }

    @Override
    public Object getAttribute(String attribute){
        try { return attrs.get(attribute).invoke(this);
        } catch (IllegalAccessException | InvocationTargetException e) { throw new RuntimeException(e); }
    }

    @Override
    public Object invoke(String actionName, Object[] params, String[] signature){
        try { return invokes.get(actionName).invoke(this, params);
        } catch (IllegalAccessException | InvocationTargetException e) { throw new RuntimeException(e); }
    }

    @Override
    public MBeanInfo getMBeanInfo() {
        try {
            ArrayList<MBeanOperationInfo> ops = new ArrayList<>();
            for(Map.Entry<String, Method> e : invokes.entrySet()) ops.add( new MBeanOperationInfo(e.getKey(), e.getValue()) );

            ArrayList<MBeanAttributeInfo> atrs = new ArrayList<>();
            for(Map.Entry<String, Method> e : attrs.entrySet()) atrs.add( new MBeanAttributeInfo(e.getKey(), e.getKey(), e.getValue(), null) );

            return new MBeanInfo(this.getClass().getName(), this.getClass().getSimpleName(),
                    atrs.toArray(new MBeanAttributeInfo[0]), new MBeanConstructorInfo[]{
                    new MBeanConstructorInfo(this.getClass().getSimpleName(), this.getClass().getConstructor())
            }, ops.toArray(new MBeanOperationInfo[0] ) , new MBeanNotificationInfo[0]);
        }catch (Exception exc){ throw new RuntimeException(exc); }
    }

    @Override
    public AttributeList getAttributes(String[] attributes) {
        AttributeList al = new AttributeList();
        for(String s: attributes) al.add(new Attribute(s, getAttribute(s)));
        return al;
    }

    @Override
    public void setAttribute(Attribute attribute){}

    @Override
    public AttributeList setAttributes(AttributeList attributes) { return null; }
}