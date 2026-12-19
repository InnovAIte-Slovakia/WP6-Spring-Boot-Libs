package com.gratex.bl.util

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.json.mapper.JsonGenericReadMapper
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic

import java.time.Duration

//import java.time.format.FormatUtils

@CompileStatic
class JsonUtils {

    static Map deserializeMap(JsonNode json, DslObject model, TransactionContext ctx, ObjectMapper mapper) {
        if (json == null)
            return null

        Map map = mapper.convertValue(json, Map.class)
        JsonGenericReadMapper genericMapper = new JsonGenericReadMapper()
        genericMapper.apply(ctx, map, model)
        return map
    }

    static MapExt deserializeEntity(JsonNode json, DslObject model, TransactionContext ctx, ObjectMapper mapper) {
        if (json == null)
            return MapExt.create(model)

        Map map = mapper.convertValue(json, Map.class)
        JsonGenericReadMapper genericMapper = new JsonGenericReadMapper()
        genericMapper.apply(ctx, map, model)
        MapExt entity = MapExt.create(model, map)
        return entity
    }

    static Map deserializePatch(JsonNode json, DslObject model, TransactionContext ctx, ObjectMapper mapper) {
        if (json == null)
            return null

        Map map = mapper.convertValue(json, Map.class)
        JsonGenericReadMapper genericMapper = new JsonGenericReadMapper()
        genericMapper.preserveNullValues(true)
        genericMapper.apply(ctx, map, model)
        return map
    }

    static String serializeDuration (Duration value) {
        final long millis = value.toMillis()

        if (millis == 0) {
            return "PT0S"
        }

        final long hours = (long) (millis / 3600000)
        long rest = millis % 3600000

        final long minutes = (long) (rest / 60000)
        rest = rest % 60000

        final long seconds = (long)(rest / 1000)
        final long restMillis = rest % 1000

        final StringBuilder builder = new StringBuilder()

        builder.append("PT")

        if (hours != 0) {
            builder.append(hours)
            builder.append('H')
        }

        if (minutes != 0) {
            builder.append(minutes)
            builder.append('M')
        }

        if (seconds != 0 || restMillis != 0) {
            addSecondsAndMillis(builder, seconds, restMillis)
        }
        return builder.toString()
    }


    static private void addSecondsAndMillis(final StringBuilder builder, final long seconds, final long restMillis) throws IOException {
        if (seconds == 0 && restMillis < 0) {
            builder.append('-')
        }

        builder.append(seconds)

        if (restMillis != 0) {
            builder.append('.')

            def tmp = ''+(restMillis > 0 ? restMillis : -restMillis)
            if(tmp.length() > 0) tmp = tmp.substring(0, Math.min(tmp.length(), 3))
            while (tmp.length() != 3) tmp = '0'+tmp

            builder.append(tmp)
        }

        builder.append('S')
    }
}
