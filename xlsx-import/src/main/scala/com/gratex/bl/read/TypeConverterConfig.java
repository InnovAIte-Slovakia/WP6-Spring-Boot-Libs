package com.gratex.bl.read;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TypeConverterConfig implements InitializingBean {

    private static volatile TypeConverterConfig instance = null;


    @Override
    public void afterPropertiesSet() throws Exception {
        instance = this;
    }

    @Value("${xlsx.read.dateTimePatterns:}")
    private List<String> datePatterns;

    public TypeConverter getTypeConverter(){
        return new TypeConverter(datePatterns);
    }


    public static TypeConverter typeConverter(){
        TypeConverterConfig c = instance;
        if(c == null) return new TypeConverter(null);
        return c.getTypeConverter();
    }

}
