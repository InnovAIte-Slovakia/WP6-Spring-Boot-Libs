// Generated/modified by AI Kilo Code, used model google/claude-sonnet-5-5: merged calendars, application wide default calendar ids, no locale
package com.gratex.bl.google;

import com.gratex.bl.interfaces.persistence.RegistryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ContextGoogleCalendar {

    @Value("${google.calendar.api.key:}")
    public String apiKey;

    @Autowired
    public RegistryService registryService;

    ConcurrentHashMap<String, GoogleCalendar> cache = new ConcurrentHashMap<>();

    /**
     * Application wide default Google calendar ids (comma separated in property
     * {@code google.calendar.api.default}), e.g. the official country calendar extended with a company calendar.
     * Holidays of all of them are merged. There is no built in default; when empty, no day is a holiday.
     * Used by {@link #get()}, i.e. also by framework features without a holiday calendar of their own
     * (e.g. workflow next working days).
     */
    @Value("${google.calendar.api.default:}")
    public List<String> defaultCalendarIds = new ArrayList<>();

    /**
     * Calendar of the application wide default calendar ids ({@link #defaultCalendarIds}), independent of the
     * locale of the current transaction.
     */
    public GoogleCalendar get(){
        return calendar(split(defaultCalendarIds));
    }

    /**
     * Calendar with holidays merged from all given Google calendar ids, e.g. official country calendar
     * extended with a custom company calendar. Order of ids is not significant. Calendars are cached per set of ids.
     *
     * @param calendarIds Google calendar ids (each may contain several comma separated ids); when null or empty,
     *                    the application wide default calendar {@link #get()} is returned
     */
    public GoogleCalendar get(Collection<String> calendarIds){
        List<String> ids = split(calendarIds);
        return ids.isEmpty() ? get() : calendar(ids);
    }

    public GoogleCalendar get(String... calendarIds){
        return get(calendarIds == null ? null : Arrays.asList(calendarIds));
    }

    private GoogleCalendar calendar(List<String> ids){
        List<String> sorted = new ArrayList<>(new TreeSet<>(ids));
        return cache.computeIfAbsent("ids:" + String.join(",", sorted), k -> create(sorted));
    }

    private GoogleCalendar create(List<String> ids){
        if(ids.size() == 1){
            return create(ids.get(0), "." + ids.get(0));
        }
        List<GoogleCalendar> calendars = new ArrayList<>();
        for(String id : ids){
            calendars.add(create(id, "." + id));
        }
        return new MergedGoogleCalendar(calendars);
    }

    private GoogleCalendar create(String id, String suffix){
        GoogleCalendar x = new GoogleCalendar(apiKey, encode(id), suffix);
        x.registryService = registryService;
        return x;
    }

    /**
     * GoogleCalendar puts the id into the URL path as is, so ids with reserved characters ({@code #}, {@code @})
     * must be percent encoded. Already encoded ids (containing {@code %}) are kept.
     */
    static String encode(String id){
        return id.contains("%") ? id : URLEncoder.encode(id, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private static List<String> split(Collection<String> ids){
        List<String> ret = new ArrayList<>();
        if(ids == null){
            return ret;
        }
        for(String s : ids){
            if(s == null){
                continue;
            }
            for(String p : s.split(",")){
                if(!p.isBlank() && !ret.contains(p.trim())){
                    ret.add(p.trim());
                }
            }
        }
        return ret;
    }

    /**
     * Calendar whose holidays are the union of holidays of several single Google calendars. Every
     * single calendar loads and caches its own data, working day computation is inherited.
     */
    static class MergedGoogleCalendar extends GoogleCalendar {

        private final List<GoogleCalendar> calendars;

        MergedGoogleCalendar(List<GoogleCalendar> calendars) {
            this.calendars = calendars;
        }

        @Override
        synchronized Map<Integer, Set<Holiday>> holidays() throws Exception {
            if(cached != null){
                return cached;
            }

            Map<Integer, Set<Holiday>> merged = new HashMap<>();
            for(GoogleCalendar calendar : calendars){
                for(Map.Entry<Integer, Set<Holiday>> e : calendar.holidays().entrySet()){
                    merged.computeIfAbsent(e.getKey(), y -> new HashSet<>()).addAll(e.getValue());
                }
            }

            // cached only when all calendars were read; a failure propagates and is retried next time
            cached = merged;
            return cached;
        }
    }
}
