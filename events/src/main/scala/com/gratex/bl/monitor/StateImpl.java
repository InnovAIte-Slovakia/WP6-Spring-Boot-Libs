package com.gratex.bl.monitor;

/* public class StateImpl {

    public static class TimedValue implements Serializable {
        final java.util.Date when = new java.util.Date();
        final Object value;

        public TimedValue(Object value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "TimedValue{" +
                    "when=" + when +
                    ", value=" + value +
                    '}';
        }
    }

    public static final ThreadLocal<String> current = new ThreadLocal<>();
    private static final Logger log =LoggerFactory.getLogger(State.class);


    static void set(String key, Object value){
        String id = current.get();
        if(id == null){
            log.warn("out of scope "+key+" / "+value);
        }else {
            set(id, key, new TimedValue( value));
        }
    }

    private static final ConcurrentHashMap<String, Map<String, Object >> data = new ConcurrentHashMap<>();

    public static Map<String, Map<String, Object>> get(){
        return data;
    }

    static void set(String id, String key, Object value){
        Map<String, Object > m = data.get(id);
        if(m == null){
            m = new ConcurrentHashMap<>();
            data.put(id, m);
        }
        m.put(key, value);
    }


} */
