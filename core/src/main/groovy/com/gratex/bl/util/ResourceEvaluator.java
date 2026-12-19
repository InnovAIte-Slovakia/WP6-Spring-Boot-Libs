// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model deepseek-v4.1-flash
package com.gratex.bl.util;

import com.gratex.bl.buildinfo.BuildInfo;
import com.gratex.bl.utils.Pair;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public interface ResourceEvaluator {

    String getExtension();
    BuildInfo getBuildInfo();
    Object evalResource(String path , Map mapBinding);

    default String getImportEnvironment() {
        return getBuildInfo().getEnvironmentType();
    }

    default String getImportInstance() {
        return getBuildInfo().getInstanceType();
    }

    default void mergeByPath(Map<String,Pair<String,Resource>>  result , ResourcePatternResolver resolver, String path, String subPath, String pattern) {
        String joined = ( subPath == null || subPath.isEmpty() ) ? path : path + "/" + subPath;
        String base = StringUtils.cleanPath(joined).replaceAll("/{2,}", "/");
        String fullPath = base + ( base.endsWith("/") || pattern.startsWith("/") ? "" : "/" );
        try {
            Resource[] parentRs = resolver.getResources("classpath*:" + fullPath + pattern);
            for ( Resource res : parentRs) {
                result.put( res.getFilename() , new Pair<>(fullPath + res.getFilename(),res));
            }
        } catch (IOException e) {
            throw new RuntimeException("Cannot get resources for path:" + fullPath , e);
        }
    }
    
    default List<Pair<String,Resource>> getResourcesInFolder(String path, String pattern ) {
        ClassLoader cl = this.getClass().getClassLoader();
        ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver(cl);
  
        Map<String,Pair<String,Resource>>  result = new HashMap<>();
        
        mergeByPath ( result, resolver, path, "", pattern);
        
        String envInfo = getImportEnvironment();
        if ( envInfo != null && !envInfo.isEmpty())
            mergeByPath ( result, resolver, path, '/'+ envInfo , pattern);

        String instanceInfo = getImportInstance();
        if ( instanceInfo != null && !instanceInfo.isEmpty())
            mergeByPath ( result, resolver, path, '/'+ instanceInfo ,pattern);

        if ( envInfo != null && !envInfo.isEmpty() && instanceInfo != null && !instanceInfo.isEmpty())
            mergeByPath ( result, resolver, path, '/'+ envInfo + '-' + instanceInfo , pattern);

        return new ArrayList<>(result.values());

    }

}