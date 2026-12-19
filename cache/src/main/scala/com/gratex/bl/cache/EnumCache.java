package com.gratex.bl.cache;

import com.google.common.cache.CacheStats;
import com.gratex.bl.boot.cache.DataCache;
import com.gratex.bl.boot.cache.Indexes;
import com.gratex.bl.boot.cache.LoadingCache;
import com.gratex.bl.boot.cache.TraversableCache;
import com.gratex.bl.cache.filters.SearchFilter;
import com.gratex.bl.cache.filters.VersionedSearchFilter;
import com.gratex.bl.events.async.ReleaseCacheActor$;
import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.bl.interfaces.cache.*;
import com.gratex.bl.interfaces.cache.release.ReleaseCache;
import com.gratex.bl.interfaces.cache.release.ReleaseCacheListener;
import com.gratex.bl.interfaces.cache.release.ReleaseCacheService;
import com.gratex.bl.observability.ObservabilityProvider;
import org.h2.mvstore.MVStore;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

//import io.micrometer.core.instrument.Tags;

@Component
public class EnumCache implements EnumCacheService, InitializingBean, DisposableBean, ApplicationContextAware {

    @Value("${cache.temp.dir:}")
    String tmpDir = "";

    @Value("${cache.item.count:1000}")
    int itmCnt = 1000;

    @Autowired(required = false)
    List<AutoEnumCacheProvider<?>> providerList;

    @Autowired(required = false)
    List<EnumCacheListener> listeners;

    @Autowired(required = false)
    ReleaseCacheService releaseCache;

    @Autowired(required = false)
    List<ReleaseCacheListener> releaseCacheListeners;

    @Autowired(required = false)
    ObservabilityProvider mr;

    private volatile DataCache cache;
    private final Map<String, AbstractEnumCache<?>> subCaches = new ConcurrentHashMap<>();
    private final Map<String, EnumCacheProvider<?>> providers = new ConcurrentHashMap<>();

    public TransactionContext transactionContext(){
        return context.getBean(TransactionContext.class);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        if(releaseCache == null) releaseCache = ReleaseCacheActor$.MODULE$;

        releaseCache.register(new ReleaseCache() {
            @Override
            public void releaseAll(long time) {
                doReleaseAll(time);
            }

            @Override
            public void release(String type) {
                doRelease(type);
            }

            @Override
            public void release(String type, Object code) {
                doRelease(type, code);
            }
        });

        if(releaseCacheListeners != null){
            for(ReleaseCacheListener l : releaseCacheListeners){
                releaseCache.register(l);
            }
        }

        File dir = tmpDir.trim().isEmpty() ? Files.createTempDirectory("enumCache").toFile() : new File(tmpDir);
        cache = new DataCache(dir, itmCnt);
        // io.micrometer.core.instrument.binder.cache.GuavaCacheMetrics.monitor(mr, cache.cache(), "enumcache");

        if ( providerList == null) return;

        for(AutoEnumCacheProvider<?> p : providerList)register(p.getName(), p);
    }

    @Override
    public Map<String, Object> cacheStats() {
        Map<String, Object> m = new HashMap<>();

        m.put("size", cache.store().size());

        MVStore db = cache.db();//.getCache();
        if(db != null){
            m.put("MVStoreCacheSize", db.getCacheSize());
            m.put("MVStoreCacheSizeUsed", db.getCacheSizeUsed());
        }

        CacheStats s = cache.cache().stats();
        if(s != null){
            m.put("MemoryHitCount", s.hitCount());
            m.put("MemoryMissCount", s.missCount());
            m.put("MemoryLoadSuccessCount", s.loadSuccessCount());
            m.put("MemoryLoadExceptionCount", s.loadExceptionCount());
            m.put("MemoryTotalLoadTime", s.totalLoadTime());
            m.put("MemoryEvictionCount", s.evictionCount());
        }

        List<Object> sub = new ArrayList<>();
        m.put("load", sub);

        for(Map.Entry<String, AbstractEnumCache<?>> e : subCaches.entrySet()){
            Object so = e.getValue().stats();
            if(so != null) {
                Map z = new HashMap();
                z.put("name", e.getKey());
                sub.add(z);
                if(so instanceof Map){
                    z.putAll((Map)so);
                }
            }
        }

        return m;
    }

    private void register(String nm, EnumCacheProvider<?> p) {
        if(nm == null || nm.trim().isEmpty())
            throw new RuntimeException("Undefined name for class: "+p);
        EnumCacheProvider<?> old = providers.put(nm.trim(), p);
        if(old != null)
            throw new RuntimeException("Duplicate name: "+nm+" for class: "+p);
    }

    @Override
    public <T> TypedEnumCache<T> register(EnumCacheProvider<T> provider) {
        String nm = provider.getName();
        register(nm, provider);
        return type(nm);
    }

    private volatile ApplicationContext context;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        context = applicationContext;
    }

    @Override
    public <T> TypedEnumCache<T> type(Class<T> tpe) {
        return type(tpe.getSimpleName());
    }

    @Override
    public <T> TypedEnumCache<T> type(String tpe) {
        if(cache == null) throw new IllegalStateException("is not initialized");

        if(tpe == null || tpe.trim().isEmpty()) throw new RuntimeException("empty type");
        String type = tpe.trim();

        AbstractEnumCache<T> c = (AbstractEnumCache<T>)subCaches.get(type);
        if(c == null){
            synchronized (providers){
                c = (AbstractEnumCache<T>)subCaches.get(type);
                if(c == null){
                    EnumCacheProvider<T> ecp = (EnumCacheProvider<T>)providers.get(type);
                    if(ecp == null) throw new RuntimeException("not found "+type);

                    Indexes<T> indexes = new Indexes<>((java.util.List)ecp.indexes());

                    SearchFilter<T> filter = ecp instanceof EnumCacheVersionedProvider<?> ?
                                                new VersionedSearchFilter<>((EnumCacheVersionedProvider<T>)ecp, context) :
                                                new SearchFilter<>(ecp);

                    if(ecp instanceof EnumCacheMemoryProvider<?>){
                        EnumCacheMemoryProvider<T> prov = (EnumCacheMemoryProvider<T>)ecp;

                        MemoryEnumCache<T> cc = new MemoryEnumCache<T>(prov, this, tpe, filter, indexes);
                        c = cc;

                        cc.register(mr, tpe);
                        //mr.gaugeMapSize("enumCache-"+tpe, Tags.empty(), cc.data);
                    }else if(ecp instanceof EnumCacheFullProvider<?>){
                        EnumCacheFullProvider<T> prov = (EnumCacheFullProvider<T>)ecp;

                        TraversableCache<T> tc = new TraversableCache<>(cache, type, prov::getTag, prov::uniqueId, prov.load(), indexes);
                        TraversableEnumCache<T> cc = new TraversableEnumCache<>(tc, this, tpe, filter);

                        tc.dataCacheStats().register(mr, tpe);

                        c = cc;
                    } else if(ecp instanceof EnumCachePartialProvider<?>){
                        EnumCachePartialProvider<T> prov = (EnumCachePartialProvider<T>)ecp;

                        indexes.filterUnique();

                        LoadingCache<T> lc = new LoadingCache<>(cache, type, prov::getTag, prov::load, prov::load, indexes);
                        LoadingEnumCache<T> cc = new LoadingEnumCache<>(lc, this, tpe, filter, prov);

                        lc.dataCacheStats().register(mr, tpe);

                        c = cc;
                    } else{
                        throw new RuntimeException("don't implement loading "+ecp);
                    }

                    subCaches.put(type, c);
                }
            }
        }
        return c;
    }

    private final List<String> releaseLog = new ArrayList<>(100);

    @Override
    public String debug(){
        StringBuilder sb = new StringBuilder();
        synchronized (releaseLog){
            for(String l : releaseLog) sb.append(l).append("<br>");
        }
        return sb.toString();
    }

    @Override
    public void release(String type, Object code) {
        doRelease(type, code);
        releaseCache.release(type, code);
    }

    void doRelease(String type, Object code) {
        AbstractEnumCache<?> c = subCaches.get(type);
        if(c != null) c.clear(code);

        if(listeners != null) {
            for(EnumCacheListener l : listeners){
                l.onRelease(type, code);
            }
        }

        synchronized (releaseLog){
            if(releaseLog.size() == 100) releaseLog.remove(99);
            releaseLog.add(0, LocalDateTime.now()+":"+type+":"+code);
        }
    }

    @Override
    public void release(String type) {
        doRelease(type);
        //if(releaseCache == null) doRelease(type); else
        releaseCache.release(type);
    }

    void doRelease(String type){
        AbstractEnumCache<?> c = subCaches.get(type);
        if(c != null) c.clear();

        if(listeners != null) {
            for(EnumCacheListener l : listeners){
                l.onRelease(type);
            }
        }

        synchronized (releaseLog){
            if(releaseLog.size() == 100) releaseLog.remove(99);
            releaseLog.add(0, LocalDateTime.now()+":"+type);
        }
    }

    @Override
    public void releaseAll(long time) {
        doReleaseAll(time);
        // if(releaseCache == null) doReleaseAll(time); else
        releaseCache.releaseAll(time);
    }

    void doReleaseAll(long time){
        for(AbstractEnumCache<?> i : subCaches.values()) i.clear();
        if(listeners != null){
            for(EnumCacheListener l : listeners) {
                l.onReleaseAll(time);
            }
        }

        synchronized (releaseLog){
            if(releaseLog.size() == 100) releaseLog.remove(99);
            releaseLog.add(0, LocalDateTime.now()+":"+time);
        }

    }

    @Override
    public void destroy(){
        if(cache != null) cache.close();
    }
}
