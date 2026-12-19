// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model deepseek-v4.1-flash
package com.gratex.bl.google;

import com.gratex.bl.interfaces.persistence.RegistryService;
import groovy.json.JsonSlurper;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.core5.http.ClassicHttpRequest;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.HttpClientResponseHandler;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Behavior-pinning tests for {@link GoogleCalendar}.
 * <p>
 * QUIRK-marked tests record non-obvious but established behavior; they are not bug claims and
 * change only with a deliberate production change.
 * <p>
 * {@link GoogleCalendar#load()} is pinned with a faked HTTP client, and the registry-backed
 * branches of {@link GoogleCalendar#holidays()} run against that fake, so no test contacts the
 * real Google Calendar endpoint. Every member is pinned through its public or package-private
 * contract.
 * <p>
 * Organized in member order. Shared fixtures stay local because this module owns no shared test
 * fixture project.
 */
class GoogleCalendarTest {

    // =====================================================================
    // constructors and configuration
    // =====================================================================

    @Test
    void defaultConstructorLeavesConfigurationUnset() {
        GoogleCalendar calendar = new GoogleCalendar();

        assertNull(calendar.apiKey);
        assertNull(calendar.group);
        assertNull(calendar.suffix);
        assertNull(calendar.cached);
    }

    @Test
    void threeArgConstructorStoresConfiguration() {
        GoogleCalendar calendar = new GoogleCalendar("key", "group", "sk");

        assertEquals("key", calendar.apiKey);
        assertEquals("group", calendar.group);
        assertEquals("sk", calendar.suffix);
    }

    // =====================================================================
    // nextWorkingDays
    // =====================================================================

    @Test
    void nextWorkingDaysWithoutFromReturnsTodaysDateForZero() throws Exception {
        LocalDate before = LocalDate.now();
        GoogleCalendar calendar = new GoogleCalendar();

        LocalDate result = calendar.nextWorkingDays(0);

        LocalDate after = LocalDate.now();
        assertFalse(result.isBefore(before));
        assertFalse(result.isAfter(after));
    }

    @Test
    void nextWorkingDaysWithZeroReturnsFromEvenOnWeekend() throws Exception {
        GoogleCalendar calendar = calendarWithCachedHolidays(Collections.emptyMap());
        LocalDate saturday = LocalDate.parse("2026-01-03");

        LocalDate result = calendar.nextWorkingDays(saturday, 0);

        assertEquals(saturday, result);
    }

    @Test
    void nextWorkingDaysSkipsWeekend() throws Exception {
        GoogleCalendar calendar = calendarWithCachedHolidays(Collections.emptyMap());

        LocalDate result = calendar.nextWorkingDays(LocalDate.parse("2026-01-09"), 1);

        assertEquals(LocalDate.parse("2026-01-12"), result);
    }

    @Test
    void nextWorkingDaysSkipsHoliday() throws Exception {
        GoogleCalendar calendar = calendarWithCachedHolidays(
                holidaysIn(2026, holiday("2026-01-13", "2026-01-13")));

        LocalDate result = calendar.nextWorkingDays(LocalDate.parse("2026-01-12"), 1);

        assertEquals(LocalDate.parse("2026-01-14"), result);
    }

    @Test
    void nextWorkingDaysCountsEachWorkingDayAcrossWeekend() throws Exception {
        GoogleCalendar calendar = calendarWithCachedHolidays(Collections.emptyMap());

        LocalDate result = calendar.nextWorkingDays(LocalDate.parse("2026-01-08"), 3);

        assertEquals(LocalDate.parse("2026-01-13"), result);
    }

    /**
     * QUIRK: a negative count runs an empty loop and returns the starting date unchanged;
     * verified at runtime; change only with a deliberate production behavior change.
     */
    @Test
    void nextWorkingDaysWithNegativeCountReturnsFrom() throws Exception {
        GoogleCalendar calendar = calendarWithCachedHolidays(Collections.emptyMap());
        LocalDate from = LocalDate.parse("2026-01-05");

        LocalDate result = calendar.nextWorkingDays(from, -2);

        assertEquals(from, result);
    }

    // =====================================================================
    // isHoliday
    // =====================================================================

    @Test
    void isHolidayReturnsTrueOnHolidayStart() throws Exception {
        GoogleCalendar calendar = calendarWithCachedHolidays(
                holidaysIn(2026, holiday("2026-01-01", "2026-01-03")));

        assertTrue(calendar.isHoliday(LocalDate.parse("2026-01-01")));
    }

    @Test
    void isHolidayReturnsTrueInsideMultiDayHoliday() throws Exception {
        GoogleCalendar calendar = calendarWithCachedHolidays(
                holidaysIn(2026, holiday("2026-01-01", "2026-01-03")));

        assertTrue(calendar.isHoliday(LocalDate.parse("2026-01-02")));
    }

    @Test
    void isHolidayReturnsTrueOnHolidayEnd() throws Exception {
        GoogleCalendar calendar = calendarWithCachedHolidays(
                holidaysIn(2026, holiday("2026-01-01", "2026-01-03")));

        assertTrue(calendar.isHoliday(LocalDate.parse("2026-01-03")));
    }

    @Test
    void isHolidayReturnsFalseTheDayBeforeHoliday() throws Exception {
        GoogleCalendar calendar = calendarWithCachedHolidays(
                holidaysIn(2026, holiday("2026-01-01", "2026-01-03")));

        assertFalse(calendar.isHoliday(LocalDate.parse("2025-12-31")));
    }

    @Test
    void isHolidayReturnsFalseTheDayAfterHoliday() throws Exception {
        GoogleCalendar calendar = calendarWithCachedHolidays(
                holidaysIn(2026, holiday("2026-01-01", "2026-01-03")));

        assertFalse(calendar.isHoliday(LocalDate.parse("2026-01-04")));
    }

    @Test
    void isHolidayReturnsFalseForYearWithoutEntry() throws Exception {
        GoogleCalendar calendar = calendarWithCachedHolidays(
                holidaysIn(2026, holiday("2026-01-01", "2026-01-03")));

        assertFalse(calendar.isHoliday(LocalDate.parse("2027-01-02")));
    }

    @Test
    void isHolidayReturnsFalseForYearWithEmptySet() throws Exception {
        GoogleCalendar calendar = calendarWithCachedHolidays(holidaysIn(2026));

        assertFalse(calendar.isHoliday(LocalDate.parse("2026-01-02")));
    }

    @Test
    void isHolidayReturnsFalseWhenRegistryFails() throws Exception {
        RegistryService registry = mock(RegistryService.class);
        when(registry.getString("google.calendar")).thenThrow(new IllegalStateException("registry down"));
        GoogleCalendar calendar = new GoogleCalendar();
        calendar.suffix = "";
        calendar.registryService = registry;

        assertFalse(calendar.isHoliday(LocalDate.parse("2026-01-01")));
    }

    @Test
    void isHolidayReadsHolidaysFromRegistry() throws Exception {
        GoogleCalendar calendar = calendarWithRegistry(
                calendarJson("2999-01-01", "2026-01-01", "2026-01-02"));

        assertTrue(calendar.isHoliday(LocalDate.parse("2026-01-01")));
        assertFalse(calendar.isHoliday(LocalDate.parse("2026-01-02")));
    }

    // =====================================================================
    // optHolidays
    // =====================================================================

    @Test
    void optHolidaysReturnsParsedHolidaysFromRegistry() throws Exception {
        GoogleCalendar calendar = calendarWithRegistry(
                calendarJson("2999-01-01", "2026-01-01", "2026-01-02"));

        Map<Integer, Set<GoogleCalendar.Holiday>> result = calendar.optHolidays();

        assertEquals(1, result.size());
        assertTrue(result.get(2026).contains(holiday("2026-01-01", "2026-01-01")));
    }

    @Test
    void optHolidaysReturnsEmptyMapWhenRegistryFails() throws Exception {
        RegistryService registry = mock(RegistryService.class);
        when(registry.getString("google.calendar")).thenThrow(new IllegalStateException("registry down"));
        GoogleCalendar calendar = new GoogleCalendar();
        calendar.suffix = "";
        calendar.registryService = registry;

        Map<Integer, Set<GoogleCalendar.Holiday>> result = calendar.optHolidays();

        assertTrue(result.isEmpty());
    }

    @Test
    void optHolidaysPrefersCachedHolidays() throws Exception {
        Map<Integer, Set<GoogleCalendar.Holiday>> cached =
                holidaysIn(2026, holiday("2026-01-01", "2026-01-01"));
        GoogleCalendar calendar = calendarWithCachedHolidays(cached);

        assertSame(cached, calendar.optHolidays());
    }

    // =====================================================================
    // holidays()
    // =====================================================================

    @Test
    void holidaysReturnsCachedMapWhenPresent() throws Exception {
        Map<Integer, Set<GoogleCalendar.Holiday>> cached = new LinkedHashMap<>();
        GoogleCalendar calendar = calendarWithCachedHolidays(cached);

        assertSame(cached, calendar.holidays());
    }

    @Test
    void holidaysParsesItemsIntoYearBuckets() throws Exception {
        GoogleCalendar calendar = calendarWithRegistry(calendarJson(
                "2999-01-01",
                "2025-12-31", "2026-01-01",
                "2026-01-01", "2026-01-02",
                "2026-07-05", "2026-07-06"));

        Map<Integer, Set<GoogleCalendar.Holiday>> result = calendar.holidays();

        assertEquals(2, result.size());
        assertEquals(setOf(holiday("2025-12-31", "2025-12-31")), result.get(2025));
        assertEquals(
                setOf(holiday("2026-01-01", "2026-01-01"), holiday("2026-07-05", "2026-07-05")),
                result.get(2026)
        );
    }

    @Test
    void holidaysDeduplicatesIdenticalItems() throws Exception {
        GoogleCalendar calendar = calendarWithRegistry(calendarJson(
                "2999-01-01",
                "2026-01-01", "2026-01-02",
                "2026-01-01", "2026-01-02"));

        Map<Integer, Set<GoogleCalendar.Holiday>> result = calendar.holidays();

        assertEquals(setOf(holiday("2026-01-01", "2026-01-01")), result.get(2026));
    }

    @Test
    void holidaysCachesTheComputedMap() throws Exception {
        GoogleCalendar calendar = calendarWithRegistry(
                calendarJson("2999-01-01", "2026-01-01", "2026-01-02"));

        Map<Integer, Set<GoogleCalendar.Holiday>> first = calendar.holidays();
        Map<Integer, Set<GoogleCalendar.Holiday>> second = calendar.holidays();

        assertSame(first, second);
        assertSame(first, calendar.cached);
    }

    @Test
    void holidaysLoadsCalendarAndStoresRawJsonWhenRegistryHasNoValue() throws Exception {
        CloseableHttpClient client = fakeClient(googleResponseJson("2026-01-01", "2026-01-02"));
        GoogleCalendar calendar = calendarWithClient(client, "key", "group");
        RegistryService registry = mock(RegistryService.class);
        calendar.registryService = registry;

        Map<Integer, Set<GoogleCalendar.Holiday>> result = calendar.holidays();

        assertEquals(setOf(holiday("2026-01-01", "2026-01-01")), result.get(2026));
        ArgumentCaptor<String> stored = ArgumentCaptor.forClass(String.class);
        verify(registry).putString(eq("google.calendar"), stored.capture());
        assertInstanceOf(Map.class, new JsonSlurper().parseText(stored.getValue()));
    }

    /**
     * QUIRK: when the stored calendar is older than a year, the reload stores
     * {@code JsonOutput.toJson(calendar)} of an already-JSON string, so the registry value becomes
     * a JSON string containing JSON, while the first branch stores a plain object; a later read
     * parses it as a String and the Map cast in the production code fails. Verified at runtime;
     * change only with a deliberate production behavior change.
     */
    @Test
    void holidaysReloadsAndStoresDoubleEncodedCalendarWhenUpdateIsStale() throws Exception {
        String stale = calendarJson("2000-01-01", "2025-01-01", "2025-01-02");
        CloseableHttpClient client = fakeClient(googleResponseJson("2026-01-01", "2026-01-02"));
        GoogleCalendar calendar = calendarWithClient(client, "key", "group");
        RegistryService registry = mock(RegistryService.class);
        when(registry.getString("google.calendar")).thenReturn(stale);
        calendar.registryService = registry;

        Map<Integer, Set<GoogleCalendar.Holiday>> result = calendar.holidays();

        assertEquals(setOf(holiday("2025-01-01", "2025-01-01")), result.get(2025));
        assertEquals(setOf(holiday("2026-01-01", "2026-01-01")), result.get(2026));
        ArgumentCaptor<String> stored = ArgumentCaptor.forClass(String.class);
        verify(registry).putString(eq("google.calendar"), stored.capture());
        assertInstanceOf(String.class, new JsonSlurper().parseText(stored.getValue()));
    }

    // =====================================================================
    // holidays(Map)
    // =====================================================================

    @Test
    void holidaysMapSubtractsOneDayFromEndDate() {
        GoogleCalendar calendar = new GoogleCalendar();

        Set<GoogleCalendar.Holiday> result = calendar.holidays(itemMap("2026-01-01", "2026-01-03"));

        assertEquals(setOf(holiday("2026-01-01", "2026-01-02")), result);
    }

    @Test
    void holidaysMapAcceptsLocalDateValues() {
        GoogleCalendar calendar = new GoogleCalendar();
        Map<String, Object> item = new HashMap<>();
        item.put("start", LocalDate.parse("2026-05-01"));
        item.put("end", LocalDate.parse("2026-05-02"));
        Map<String, Object> payload = new HashMap<>();
        payload.put("items", Collections.singletonList(item));

        Set<GoogleCalendar.Holiday> result = calendar.holidays(payload);

        assertEquals(setOf(holiday("2026-05-01", "2026-05-01")), result);
    }

    @Test
    void holidaysMapReturnsEmptySetForNoItems() {
        GoogleCalendar calendar = new GoogleCalendar();

        Set<GoogleCalendar.Holiday> result = calendar.holidays(constantPayload("items", new ArrayList<>()));

        assertTrue(result.isEmpty());
    }

    /**
     * QUIRK: a payload without an "items" key fails with NullPointerException because the
     * returned null list is iterated directly; verified at runtime; change only with a deliberate
     * production behavior change.
     */
    @Test
    void holidaysMapThrowsWhenItemsAreMissing() {
        GoogleCalendar calendar = new GoogleCalendar();

        assertThrows(NullPointerException.class, () -> calendar.holidays(new HashMap<>()));
    }

    // =====================================================================
    // isWeekend
    // =====================================================================

    @ParameterizedTest
    @EnumSource(DayOfWeek.class)
    void isWeekendMatchesSaturdayAndSunday(DayOfWeek day) {
        GoogleCalendar calendar = new GoogleCalendar();
        LocalDate date = LocalDate.of(2026, 1, 5).with(TemporalAdjusters.nextOrSame(day));

        boolean expected = day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;

        assertEquals(expected, calendar.isWeekend(date));
    }

    // =====================================================================
    // workingDays
    // =====================================================================

    @Test
    void workingDaysReturnsZeroWhenFromIsNull() throws Exception {
        GoogleCalendar calendar = calendarWithCachedHolidays(Collections.emptyMap());

        assertEquals(0, calendar.workingDays(null, LocalDate.parse("2026-01-05")));
    }

    @Test
    void workingDaysReturnsZeroWhenToIsNull() throws Exception {
        GoogleCalendar calendar = calendarWithCachedHolidays(Collections.emptyMap());

        assertEquals(0, calendar.workingDays(LocalDate.parse("2026-01-05"), null));
    }

    @Test
    void workingDaysIncludesBothBoundaries() throws Exception {
        GoogleCalendar calendar = calendarWithCachedHolidays(Collections.emptyMap());

        int result = calendar.workingDays(LocalDate.parse("2026-01-05"), LocalDate.parse("2026-01-09"));

        assertEquals(5, result);
    }

    @Test
    void workingDaysExcludesWeekend() throws Exception {
        GoogleCalendar calendar = calendarWithCachedHolidays(Collections.emptyMap());

        int result = calendar.workingDays(LocalDate.parse("2026-01-09"), LocalDate.parse("2026-01-12"));

        assertEquals(2, result);
    }

    @Test
    void workingDaysIsSymmetricForReversedRange() throws Exception {
        GoogleCalendar calendar = calendarWithCachedHolidays(Collections.emptyMap());

        int forward = calendar.workingDays(LocalDate.parse("2026-01-05"), LocalDate.parse("2026-01-09"));
        int reversed = calendar.workingDays(LocalDate.parse("2026-01-09"), LocalDate.parse("2026-01-05"));

        assertEquals(5, forward);
        assertEquals(forward, reversed);
    }

    @Test
    void workingDaysExcludesHoliday() throws Exception {
        GoogleCalendar calendar = calendarWithCachedHolidays(holidaysIn(2026, holiday("2026-01-07", "2026-01-07")));

        int result = calendar.workingDays(LocalDate.parse("2026-01-05"), LocalDate.parse("2026-01-09"));

        assertEquals(4, result);
    }

    @Test
    void workingDaysOfWeekendOnlyRangeIsZero() throws Exception {
        GoogleCalendar calendar = calendarWithCachedHolidays(Collections.emptyMap());

        int result = calendar.workingDays(LocalDate.parse("2026-01-03"), LocalDate.parse("2026-01-04"));

        assertEquals(0, result);
    }

    @Test
    void workingDaysOfSingleWeekdayIsOne() throws Exception {
        GoogleCalendar calendar = calendarWithCachedHolidays(Collections.emptyMap());
        LocalDate monday = LocalDate.parse("2026-01-05");

        assertEquals(1, calendar.workingDays(monday, monday));
    }

    @Test
    void workingDaysOfSingleWeekendDayIsZero() throws Exception {
        GoogleCalendar calendar = calendarWithCachedHolidays(Collections.emptyMap());
        LocalDate saturday = LocalDate.parse("2026-01-03");

        assertEquals(0, calendar.workingDays(saturday, saturday));
    }

    // =====================================================================
    // Holiday
    // =====================================================================

    @Test
    void holidayToStringFormatsStartAndEnd() {
        assertEquals("2026-01-01-2026-01-03", holiday("2026-01-01", "2026-01-03").toString());
    }

    @Test
    void holidayEqualsMatchesSameRange() {
        assertEquals(holiday("2026-01-01", "2026-01-03"), holiday("2026-01-01", "2026-01-03"));
    }

    @Test
    void holidayEqualsRejectsDifferentStart() {
        assertNotEquals(holiday("2026-01-01", "2026-01-03"), holiday("2026-01-02", "2026-01-03"));
    }

    @Test
    void holidayEqualsRejectsDifferentEnd() {
        assertNotEquals(holiday("2026-01-01", "2026-01-03"), holiday("2026-01-01", "2026-01-04"));
    }

    @Test
    void holidayEqualsRejectsNull() {
        assertFalse(holiday("2026-01-01", "2026-01-03").equals(null));
    }

    @Test
    void holidayEqualsRejectsOtherType() {
        assertFalse(holiday("2026-01-01", "2026-01-03").equals("2026-01-01-2026-01-03"));
    }

    @Test
    void holidayHashCodeMatchesForEqualRanges() {
        assertEquals(
                holiday("2026-01-01", "2026-01-03").hashCode(),
                holiday("2026-01-01", "2026-01-03").hashCode()
        );
    }

    // =====================================================================
    // load
    // =====================================================================

    @Test
    void loadMapsResponseItemsAndStampsUpdatedDate() throws Exception {
        CloseableHttpClient client = fakeClient(googleResponseJson(
                "2026-01-01", "2026-01-02",
                "2026-12-24", "2026-12-27"));
        GoogleCalendar calendar = calendarWithClient(client, "key", "group");

        LocalDate before = LocalDate.now();
        String result = calendar.load();
        LocalDate after = LocalDate.now();

        Map<String, Object> parsed = (Map<String, Object>) new JsonSlurper().parseText(result);
        LocalDate updated = LocalDate.parse(parsed.get("updated").toString());
        assertFalse(updated.isBefore(before));
        assertFalse(updated.isAfter(after));

        List<Map<String, Object>> items = (List<Map<String, Object>>) parsed.get("items");
        assertEquals(2, items.size());
        assertEquals("2026-01-01", items.get(0).get("start"));
        assertEquals("2026-01-02", items.get(0).get("end"));
        assertEquals("2026-12-24", items.get(1).get("start"));
        assertEquals("2026-12-27", items.get(1).get("end"));
    }

    @Test
    void loadRequestsEventsForConfiguredGroupAndKey() throws Exception {
        CloseableHttpClient client = fakeClient(googleResponseJson());
        GoogleCalendar calendar = calendarWithClient(
                client,
                "KEY123",
                "en.slovak.official%23holiday%40group.v.calendar.google.com"
        );

        calendar.load();

        ArgumentCaptor<ClassicHttpRequest> request = ArgumentCaptor.forClass(ClassicHttpRequest.class);
        verify(client).execute(request.capture(), Mockito.<HttpClientResponseHandler<String>>any());
        assertEquals("GET", request.getValue().getMethod());
        assertEquals("https://www.googleapis.com/calendar/v3/calendars/"
                        + "en.slovak.official%23holiday%40group.v.calendar.google.com/events?key=KEY123",
                request.getValue().getUri().toString());
    }

    @Test
    void loadReturnsEmptyItemsForEmptyResponse() throws Exception {
        CloseableHttpClient client = fakeClient(googleResponseJson());
        GoogleCalendar calendar = calendarWithClient(client, "key", "group");

        Map<String, Object> parsed = (Map<String, Object>) new JsonSlurper().parseText(calendar.load());

        assertTrue(((List<?>) parsed.get("items")).isEmpty());
    }

    /**
     * QUIRK: a response without an "items" key fails with NullPointerException because the
     * returned null list is iterated directly; verified at runtime; change only with a deliberate
     * production behavior change.
     */
    @Test
    void loadThrowsWhenResponseHasNoItems() throws Exception {
        CloseableHttpClient client = fakeClient("{\"updated\":\"2026-01-01\"}");
        GoogleCalendar calendar = calendarWithClient(client, "key", "group");

        assertThrows(NullPointerException.class, calendar::load);
    }

    // =====================================================================
    // client
    // =====================================================================

    @Test
    void clientBuildsUsableHttpClient() throws Exception {
        GoogleCalendar calendar = new GoogleCalendar();

        try (CloseableHttpClient client = calendar.client()) {
            assertNotNull(client);
        }
    }

    // =====================================================================
    // local fixtures
    // =====================================================================

    private static GoogleCalendar calendarWithRegistry(String json) {
        RegistryService registry = mock(RegistryService.class);
        when(registry.getString("google.calendar")).thenReturn(json);
        GoogleCalendar calendar = new GoogleCalendar();
        calendar.suffix = "";
        calendar.registryService = registry;
        return calendar;
    }

    private static GoogleCalendar calendarWithCachedHolidays(Map<Integer, Set<GoogleCalendar.Holiday>> cached) {
        GoogleCalendar calendar = new GoogleCalendar();
        calendar.cached = cached;
        return calendar;
    }

    private static GoogleCalendar calendarWithClient(CloseableHttpClient client, String apiKey, String group) {
        return new GoogleCalendar(apiKey, group, "") {
            @Override
            CloseableHttpClient client() {
                return client;
            }
        };
    }

    private static CloseableHttpClient fakeClient(String... responseBodies) throws Exception {
        CloseableHttpClient client = mock(CloseableHttpClient.class);
        AtomicInteger nextResponse = new AtomicInteger();
        when(client.execute(Mockito.any(ClassicHttpRequest.class), Mockito.<HttpClientResponseHandler<String>>any()))
                .thenAnswer(invocation -> {
                    int index = Math.min(nextResponse.getAndIncrement(), responseBodies.length - 1);
                    ClassicHttpResponse response = mock(ClassicHttpResponse.class);
                    when(response.getEntity())
                            .thenReturn(new StringEntity(responseBodies[index], ContentType.APPLICATION_JSON));
                    HttpClientResponseHandler<?> handler = invocation.getArgument(1);
                    return handler.handleResponse(response);
                });
        return client;
    }

    private static String googleResponseJson(String... startEndPairs) {
        StringBuilder items = new StringBuilder();
        for (int i = 0; i < startEndPairs.length; i += 2) {
            if (items.length() > 0) {
                items.append(',');
            }
            items.append("{\"start\":{\"date\":\"").append(startEndPairs[i])
                    .append("\"},\"end\":{\"date\":\"").append(startEndPairs[i + 1]).append("\"}}");
        }
        return "{\"items\":[" + items + "]}";
    }

    private static String calendarJson(String updated, String... startEndPairs) {
        StringBuilder items = new StringBuilder();
        for (int i = 0; i < startEndPairs.length; i += 2) {
            if (items.length() > 0) {
                items.append(',');
            }
            items.append("{\"start\":\"").append(startEndPairs[i])
                    .append("\",\"end\":\"").append(startEndPairs[i + 1]).append("\"}");
        }
        return "{\"updated\":\"" + updated + "\",\"items\":[" + items + "]}";
    }

    private static Map<String, Object> itemMap(String start, String end) {
        Map<String, Object> item = new HashMap<>();
        item.put("start", start);
        item.put("end", end);
        Map<String, Object> payload = new HashMap<>();
        payload.put("items", Collections.singletonList(item));
        return payload;
    }

    private static Map<String, Object> constantPayload(String key, Object value) {
        Map<String, Object> payload = new HashMap<>();
        payload.put(key, value);
        return payload;
    }

    private static Map<Integer, Set<GoogleCalendar.Holiday>> holidaysIn(
            int year, GoogleCalendar.Holiday... holidays) {
        Map<Integer, Set<GoogleCalendar.Holiday>> map = new HashMap<>();
        map.put(year, new HashSet<>(Arrays.asList(holidays)));
        return map;
    }

    private static GoogleCalendar.Holiday holiday(String start, String end) {
        return new GoogleCalendar.Holiday(LocalDate.parse(start), LocalDate.parse(end));
    }

    private static Set<GoogleCalendar.Holiday> setOf(GoogleCalendar.Holiday... holidays) {
        return new HashSet<>(Arrays.asList(holidays));
    }
}
