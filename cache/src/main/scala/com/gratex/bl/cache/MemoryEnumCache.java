package com.gratex.bl.cache;

import com.gratex.bl.boot.cache.Exceptions;
import com.gratex.bl.boot.cache.Indexes;
import com.gratex.bl.cache.filters.SearchFilter;
import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.bl.interfaces.cache.EnumCacheMemoryProvider;
import com.gratex.bl.interfaces.cache.EnumSearchMode;
import com.gratex.bl.interfaces.cache.TaggedEntity;
import com.gratex.bl.interfaces.persistence.EntityManager;
import com.gratex.bl.interfaces.persistence.EntityRepository;
import com.gratex.bl.object.MapExt;
import com.gratex.bl.observability.ObservabilityProvider;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class MemoryEnumCache<T> extends AbstractEnumCache<T> implements BaseTraversableCache<T> {

    final EnumCacheMemoryProvider<T> provider;
    final Indexes<T> indexes;

    boolean inited = false;
    final LinkedHashMap<Object, T> data = new LinkedHashMap<>();

    public MemoryEnumCache(EnumCacheMemoryProvider<T> provider, EnumCache enumCache, String name, SearchFilter<T> filter, Indexes<T> indexes) {
        super(enumCache, name, filter);
        this.provider = provider;
        this.indexes = indexes;
    }

    void init(){
        if(!inited){
            long start = System.currentTimeMillis();
            provider.load().forEach(t -> {
                data.put(provider.uniqueId(t), t);
                indexes.update(t, t);
            } );
            addLoadTime(System.currentTimeMillis() - start);
            inited = true;
        }
    }

    @Override
    public T lookupFirst(String index, Object value) {
        List<T> l = lookup(index, value);
        if(l == null || l.isEmpty()) return null;
        return l.get(0);
    }

    @Override
    public synchronized List<T> lookup(String index, Object value) {
        init();
        return (List)indexes.get(index, value);
    }

    String tag = null;


    private List<MapExt> managerData(){
        if(!provider.transactionContextLookup()){
            return null;
        }

        TransactionContext tcx = enumCache.transactionContext();

        EntityManager m = tcx.getEntityManager();
        if(m != null){
            List<MapExt> l = m.find((EntityRepository)provider, null);
            if(l == null || l.isEmpty()) return null;
            return l;
        }
        return null;
    }

    private T tctxValue(T t, List<MapExt> l){
        if(l != null && !l.isEmpty()){
            Object tId = provider.uniqueId(t);
            if(tId == null){
                return t;
            }
            for(MapExt e : l){
                Object tctxId = provider.uniqueId((T)e);
                if(tctxId != null && Objects.equals(tId, tctxId)){
                    return (T)e;
                }
            }
        }
        return t;
    }

    @Override
    public synchronized String tag() {
        if(tag != null) return tag;
        init();
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            for(T t : data.values()) md.update(provider.getTag(t).getBytes(StandardCharsets.UTF_8));
            tag = Base64.getEncoder().encodeToString(md.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }

        return tag;
    }

    @Override
    public T find(Object code) {
        checkCode(code);
        synchronized(this) {
            init();
            return tctxValue( data.get(code.toString()), managerData() ); // EnumCacheFullProvider.uniqueId = String uniqueId(T t)
        }
    }

    @Override
    public T find(EnumSet<EnumSearchMode> options, Object code) {
        checkCode(code);
        T v;
        synchronized(this) {
            init();
            v = tctxValue( data.get(code.toString()), managerData() );  // EnumCacheFullProvider.uniqueId = String uniqueId(T t)
        }
        if (v == null) return null;
        return searchFilter().get(options).test(v) ? v : null;
    }

    @Override
    public TaggedEntity<T> findWithTag(Object code) {
        checkCode(code);
        T t;
        synchronized(this) {
            init();
            t = tctxValue( data.get(code), managerData() );  // EnumCacheFullProvider.uniqueId = String uniqueId(T t)
        }
        if (t == null) return null;
        return new TaggedEntity<>(t, provider.getTag(t));
    }

    @Override
    public synchronized T doGet(Object code) {
        init();
        T t = tctxValue( data.get(code.toString()), managerData() );  // EnumCacheFullProvider.uniqueId = String uniqueId(T t)
        if(t == null) throw Exceptions.missing(code, provider.getName());
        return t;
    }

    @Override
    public TaggedEntity<T> doGetTag(Object code) {
        T t = doGet(code);
        return new TaggedEntity<>(t, provider.getTag(t));
    }

    @Override
    public void forEach(Consumer<? super T> block) {
        ArrayList<T> l;
        synchronized(this) {
            init();
            if(!provider.transactionContextLookup()){
                l = new ArrayList<>(data.values());
            }else{
                List<MapExt> x = managerData();

                Collection<T> v = data.values();
                l = new ArrayList<>(v.size());
                for(T t: v) l.add(tctxValue(t, x));
            }
        }
        for(T t : l) block.accept(t);
    }

    @Override
    public synchronized Map<Object, T> get(EnumSet<EnumSearchMode> options, Set<Object> codes) {
        init();
        Map<Object, T> m = new HashMap<>(codes.size());
        Predicate<T> tst = searchFilter().get(options);

        List<MapExt> x = managerData();
        for(Object k : codes){
            T v = tctxValue( data.get(k.toString()), x );  // EnumCacheFullProvider.uniqueId = String uniqueId(T t)
            if(v != null && tst.test(v) )
                m.put(k, v);
        }
        return m;
    }

    @Override
    public synchronized Map<Object, T> get(Set<Object> codes) {
        init();
        Map<Object, T> m = new HashMap<>(codes.size());

        List<MapExt> x = managerData();
        for(Object k : codes){
            T t = tctxValue( data.get(k.toString()), x );  // EnumCacheFullProvider.uniqueId = String uniqueId(T t)
            if(t != null)
                m.put(k, t);
        }
        return m;
    }

    @Override
    public void clear(Object code) {
        clear();
    }

    @Override
    public void clear() {
        synchronized(this) {
            indexes.clear();
            data.clear();
            tag = null;
            inited = false;
        }

        if(provider.loadAfterRelease()){
            synchronized(this) {
                init();
            }
        }
    }

    private final AtomicLong loadCount = new AtomicLong();
    private final AtomicLong loadTime = new AtomicLong();

    void addLoadTime(long time) {
        loadCount.incrementAndGet();
        loadTime.addAndGet(time);

        AtomicInteger i = loadGauge;
        if(i != null) i.incrementAndGet();

        AtomicLong f = timeGauge;
        if(f != null) f.set(time);
    }

    @Override
    public Object stats() {
        if(loadCount.get() == 0) return null;
        HashMap<String, Long> m = new HashMap<>(2);
        m.put("loadCount", loadCount.get());
        m.put("loadTime", loadTime.get());
        return m;
    }

    volatile AtomicInteger loadGauge = null;
    volatile AtomicLong timeGauge = null;

    public void register(ObservabilityProvider mr, String nm){
        if(mr != null) {
            loadGauge = new AtomicInteger();
            timeGauge = new AtomicLong();
        }
    }

}
