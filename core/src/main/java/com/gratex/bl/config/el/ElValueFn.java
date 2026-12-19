package com.gratex.bl.config.el;

//import org.springframework.beans.BeansException;
//import org.springframework.beans.factory.config.BeanExpressionContext;
//import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
//import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
//import org.springframework.context.expression.StandardBeanExpressionResolver;
//import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class ElValueFn /*implements BeanFactoryPostProcessor */{

    public static String decode(String prop){
        if(prop == null) return null;

        HashMap<String, Function<String, String>> funcs = new HashMap<>();
        funcs.put("{b64}", in -> {
            return new String(Base64.getDecoder().decode(in.replace("\n" , "" ).replace("\r","")), StandardCharsets.UTF_8);
        });

        funcs.put("{file}", nm -> {
            try(FileInputStream in = new FileInputStream(nm);
                InputStreamReader isr = new InputStreamReader(in, StandardCharsets.UTF_8)) {

                int r;
                char[] buff = new char[1024];
                StringBuilder sb = new StringBuilder();

                while ((r = isr.read(buff)) != -1){
                    sb.append(buff, 0, r);
                }

                return sb.toString();
            } catch (IOException e) {
                throw new RuntimeException("unable to read "+nm ,e);
            }
        });

        for(Map.Entry<String, Function<String, String>> e : funcs.entrySet()){
            if(prop.contains(e.getKey())){
                return tokenize(prop, e.getKey(), e.getValue());
            }
        }

        return prop;
    }

    private static String tokenize(String in, String t, Function<String, String> tr){
        int i = in.indexOf(t);
        int j = in.indexOf(t, i + 1);

        if(i == -1 || j == -1) throw new RuntimeException("wrong format "+in+" / "+t);
        int l = 0;

        StringBuilder sb = new StringBuilder();
        while(i >= 0 && j >= 0){
            sb.append(in, l, i);
            sb.append( tr.apply(in.substring(i+t.length(), j)) );

            l = j + t.length();

            i = in.indexOf(t, j + 1);
            j = i == -1 ? -1 : in.indexOf(t, i + 1);

            if(i > 0 && i == 1) throw new RuntimeException("wrong format "+in+" / "+t);
        }

        sb.append(in.substring(l));

        return sb.toString();
    }

//    @Override
//    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
//        beanFactory.setBeanExpressionResolver(new StandardBeanExpressionResolver(){
//            @Override
//            protected void customizeEvaluationContext(StandardEvaluationContext evalContext) {
//                try {
//                    evalContext.registerFunction("decode", ElValueFn.class.getMethod("decode", String.class));
//                } catch (NoSuchMethodException e) {
//                    throw new RuntimeException(e);
//                }
//            }
//        });
//    }

}
