package com.gratex.bl.util

import com.google.common.hash.HashFunction
import groovy.transform.CompileStatic
import org.bson.types.Binary

import java.nio.charset.StandardCharsets

@CompileStatic
class HashUtils {

    /**
     * Uses guava lib to calculate hash from entity taking only specified properties.
     * All arrays in entity are expected to be already in canonical form - sorted by selected stable order
     * @param algorithm one of provided in guava
     * @param map entity value
     * @param properties contains Map of relevant properties to be hashed. Key is property name, value is null if property is simple type,
     * otherwise it is Map of relevant properties in sub level ( which is map or a collection )
     * @return hash value as bytes
     */
    static Binary calculateHash(HashFunction algorithm, Map map, Map properties) {
        StringBuilder sb = new StringBuilder()
        calculateHashString( sb , map, properties )

        return new Binary(algorithm.hashString( sb, StandardCharsets.UTF_8).asBytes())

    }

    static void calculateHashString(StringBuilder sb, Map map, Map properties) {
        boolean next
        sb.append('{')
        for ( entry in properties ) {
            Object value = map.get(entry.key)
            if ( entry.value instanceof String ) {
                Object value2 = map.get(entry.value)
                if ( FastUtils.equal(value,value2))
                    continue
            }

            if ( next )
                sb.append(',')
            next = true
            if ( entry.value instanceof Map ) {
                if (value instanceof Map) {
                    calculateHashString(sb,value,(Map)entry.value)
                } else if (value instanceof Iterable) {
                    sb.append('[')
                    for ( item in value)
                        calculateHashString(sb,(Map)item,(Map)entry.value)
                    sb.append(']')
                } else if ( value != null)
                    sb.append(value.toString())
            } else if ( value != null) {
                sb.append(value.toString())
            }
        }
        sb.append('}')
    }
}
