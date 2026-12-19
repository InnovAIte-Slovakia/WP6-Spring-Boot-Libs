package com.gratex.bl.google;


import com.gratex.bl.interfaces.persistence.RegistryService;
import groovy.json.JsonOutput;
import groovy.json.JsonSlurper;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactoryBuilder;
import org.apache.hc.client5.http.ssl.TrustAllStrategy;
import org.apache.hc.core5.ssl.SSLContextBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;


/**
 * https://gist.github.com/dhoeric/76bd1c15168ee0ee61ad3bf1730dcb65
 * https://www.googleapis.com/calendar/v3/calendars/en.slovak.official%23holiday%40group.v.calendar.google.com/events?key=&lt;API_KEY&gt;
 * */

public class GoogleCalendar {

    final static Logger LOG = LoggerFactory.getLogger(GoogleCalendar.class);

    public String apiKey;
    
    public String group;

    public GoogleCalendar() {
        // @Component
    }

    public String suffix;
    
    public GoogleCalendar(String apiKey, String group, String suffix) {
        this.apiKey = apiKey;
        this.group = group;
        this.suffix = suffix;
    }

    @Autowired
    public RegistryService registryService;

    public LocalDate nextWorkingDays(int n) throws Exception{
        return nextWorkingDays(LocalDate.now(), n);
    }


    public LocalDate nextWorkingDays(LocalDate from, int n) throws Exception {
        LocalDate x = from;
        for(int i = 0; i < n; i++){
            x = x.plusDays(1);
            while ( x.getDayOfWeek() == DayOfWeek.SATURDAY || x.getDayOfWeek() == DayOfWeek.SUNDAY || isHoliday(x)){
                x = x.plusDays(1);
            }
        }
        return x;
    }

    public boolean isHoliday(LocalDate date) throws Exception {
        Map<Integer, Set<Holiday>> h = optHolidays();
        Set<Holiday> x = h.get(date.getYear());
        if(x != null){
            for(Holiday holiday : x){
                if( ( holiday.start.isBefore(date) || holiday.start.isEqual(date) ) &&
                        ( holiday.end.isAfter(date)    || holiday.end.isEqual(date) ) ){
                    return true;
                }
            }
        }
        return false;
    }

    public Map<Integer, Set<Holiday>> cached = null;

    Map<Integer, Set<Holiday>> optHolidays() throws Exception{
        try{
            return holidays();
        } catch (Exception e) {
            LOG.error("Error getting google calendar data: "+e.getMessage(), e);
            return Collections.emptyMap();
        }
    }

    synchronized Map<Integer, Set<Holiday>> holidays() throws Exception{
        if(cached != null){
            return cached;
        }

        String calendar = registryService.getString("google.calendar"+suffix);
        if(calendar == null){
            calendar = load();
            registryService.putString("google.calendar"+suffix, calendar);
        }

        Map c = (Map) new JsonSlurper().parseText(calendar);
        Set<Holiday> h = holidays(c);

        LocalDate updated = LocalDate.parse( c.get("updated").toString() );
        if(updated.plusYears(1).isBefore(LocalDate.now())){
            calendar = load();
            registryService.putString("google.calendar"+suffix, JsonOutput.toJson(calendar));

            Map cn = (Map) new JsonSlurper().parseText(calendar);
            Set<Holiday> hn = holidays(cn);
            hn.addAll(h);
            h = hn;

        }

        Map<Integer, Set<Holiday>> r = new HashMap<>();
        for(Holiday z : h){
            Integer y = z.start.getYear();
            Set<Holiday> s = r.get(y);
            if(s == null){
                s = new HashSet<>();
                r.put(y, s);
            }
            s.add(z);
        }

        cached = r;

        return cached;

    }

    Set<Holiday> holidays(Map c){
        Set<Holiday> ret = new HashSet<>();
        List items = (List)c.get("items");
        for(Object o : items){
            Map item = (Map)o;
            LocalDate start = LocalDate.parse(item.get("start").toString());
            LocalDate end = LocalDate.parse(item.get("end").toString()).minusDays(1);
            ret.add(new Holiday(start, end));
        }
        return ret;
    }

    public boolean isWeekend(LocalDate d) {
        //TODO: take weekend days from calendar
        return d.getDayOfWeek() == DayOfWeek.SATURDAY || d.getDayOfWeek() == DayOfWeek.SUNDAY;
    }

    /**
     *
     * @param from Date from
     * @param to Date to
     * @return return number of working days including the date from and to
     * @throws Exception
     */
    public int workingDays(LocalDate from, LocalDate to)  throws Exception {
        if (from == null || to == null)
            return 0;

        LocalDate start = from.isBefore(to) ? from : to;
        LocalDate end   = from.isBefore(to) ? to   : from;

        int count = 0;
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            if (isWeekend(d))
                continue;
            if (isHoliday(d))
                continue;
            count++;
        }
        return count;
    }

    public static class Holiday {
        LocalDate start;
        LocalDate end;

        public Holiday(LocalDate start, LocalDate end) {
            this.start = start;
            this.end = end;
        }

        public String toString(){
            return start.toString()+"-"+end.toString();
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Holiday holyday)) return false;
            return Objects.equals(start, holyday.start) && Objects.equals(end, holyday.end);
        }

        @Override
        public int hashCode() {
            return Objects.hash(start, end);
        }
    }

    String load() throws Exception{
        try(CloseableHttpClient c = client()){
            HttpGet get = new HttpGet("https://www.googleapis.com/calendar/v3/calendars/"+group+"/events?key="+apiKey);

            return c.execute(get, res -> {
                Map x = (Map)new JsonSlurper().parse(res.getEntity().getContent(), "UTF-8");
                List items = (List)x.get("items");

                List ret = new ArrayList();
                for(Object o : items){
                    Map item = (Map)o;
                    Map start = (Map)item.get("start");
                    Map end = (Map)item.get("end");

                    Map y = new HashMap();
                    ret.add(y);

                    y.put("start", start.get("date") );
                    y.put("end", end.get("date") );
                }

                Map m = new HashMap();
                m.put("updated", LocalDate.now().toString());
                m.put("items", ret);

                return JsonOutput.toJson(m);
            } );
        }
    }

    CloseableHttpClient client() throws Exception{
        return HttpClients.custom()
                .setConnectionManager(PoolingHttpClientConnectionManagerBuilder.create()
                        .setSSLSocketFactory(SSLConnectionSocketFactoryBuilder.create()
                                .setSslContext(SSLContextBuilder.create()
                                        .loadTrustMaterial(TrustAllStrategy.INSTANCE)
                                        .build())
                                .setHostnameVerifier(NoopHostnameVerifier.INSTANCE)
                                .build())
                        .build())
                .build();
    }

}
