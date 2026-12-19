package com.gratex.bl.util

import com.gratex.bl.util.convert.Converter
import com.ibm.icu.text.Transliterator
import groovy.transform.CompileStatic
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

import java.text.Normalizer
import java.util.concurrent.ConcurrentHashMap

@Component
@CompileStatic
class ConversionUtils implements InitializingBean{

    private static final ThreadLocal<Transliterator> transliteratorV2Holder = new ThreadLocal<Transliterator>() {
        @Override
        protected Transliterator initialValue() {
            return Transliterator.getInstance("Any-Latin; Latin-ASCII")
        }

    }

    @Autowired
    List<Converter> converters

    Map<Class, Converter> converterMap

    static Map<String, Transliterator> transliteratorCache = new ConcurrentHashMap<>()

    @Override
    void afterPropertiesSet() throws Exception {
        converterMap = new HashMap<>()
        for(Converter c : converters){
            def old = converterMap.put(c.cls, c)
            if(old != null)
                throw new IllegalArgumentException('Duplicate converter for '+c.cls+' '+c+' '+old)
        }
    }

    def <T> T convert(Class<T> cls, String val) {
        if(cls == String) return (T)val
        def c = converterMap.get(cls)
        if(c == null)
            throw new IllegalArgumentException('Undefined converter for '+cls)
        return c.convert(val)
    }

    String stripAccents(String s){
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{InCombiningDiacriticalMarks}+", '')
    }

    @Value('${application.transliterate.id:Any-Latin}')
    String transliterateId

    List<String> transliterate(String s){
        return transliterate( s, this.transliterateId)
    }

    /**
     * normalizes input string for search using transliteration, removes accents and converts to lowercase.
     * @param s
     * @param transliterateId
     * @return normalized strings in several variants. all of them should be searched for match
     */
    List<String> transliterate(String s, String transliterateId){
        if ( s == null)
            return null

        def r = transliterateInternal(s)

        String tl = getTransliterator(transliterateId).transform(s)
        if(tl != null) r.add(tl)

        HashSet<String> ns = new HashSet<>(r.size())
        for(x in r) ns.add(stripAccents(x).toLowerCase())

        //currently there is only one option but interface returns list
        return ns.toList()
    }
    //Transliterator objects are stateless; they retain no information between calls to transliterate(). As a result, threads may share transliterators without synchronizing them.
    Transliterator getTransliterator(String id) {
        Transliterator t = transliteratorCache.get(id)
        if( t == null ) {
            t = Transliterator.getInstance(id)
            transliteratorCache.put(id, t)
        }
        return t
    }

    @Value('${application.transliterate.v2.enabled:false}')
    boolean enabled = false

    /**
    * Transliterate string, can be old style through NLSISTransliterator or by Any-Latin;Latin-Ascii transliterator
    * controlled by application.transliterate.v2.enabled parameter, if true, Any-Latin;Latin-ASCII transliterator will be used
    * @param value
    * @return transliterated strings
    */
    private Set<String> transliterateInternal(String value) {
        if(!enabled){
            return NLSISTransliterator.transliterate(value)
        }

        Set<String> s = new HashSet<>()
        s.add(transliteratorV2Holder.get().transliterate(value))
        return s

    }

}
