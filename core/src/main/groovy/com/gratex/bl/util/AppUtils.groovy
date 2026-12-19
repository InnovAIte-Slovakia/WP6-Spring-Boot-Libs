package com.gratex.bl.util


import groovy.transform.CompileStatic

import java.text.Normalizer

@CompileStatic
class AppUtils {

    static NLSISTransliterator transliterator = new NLSISTransliterator()

    static List<String> transliterate ( String text ) {
        if (!text || !text.trim())
            return []

        String[] words = text.split ()
        List<String> result = []
        for ( word in words)
            result.addAll ( transliterator.transliterate(word.toLowerCase()) )

        return result
    }

    static Map searchFields(Map fields) {
        return fields

    /*    Map result = [:]

        for ( entry in fields ) {
            RuleUtils.appendRule((Map)entry.value, 'textSearch') { RuleContext ctx ->
                def value = ctx.value
                if (!value)
                    return

                Set transliteratedStrings = []

                if (value instanceof LocalizedString && ((LocalizedString)value).localized != null) {
                    for (localized in ((LocalizedString)value).localized.values())
                        transliteratedStrings.addAll(transliterate(localized))
                } else if (value instanceof Collection) {
                    for (localized in value)
                        transliteratedStrings.addAll(transliterate(localized.toString()))
                } else {
                    transliteratedStrings.addAll(transliterate(value.toString()))

                }

                Map entity = (Map) ctx.entity
                entity[ctx.name + '_search'] = transliteratedStrings
            }

            result.put ( (String)entry.key + "_search",
                    [
                            type : 'array',
                            items : [type : "string"],
                            calculated : true,
                            index : [text : true]
                    ]
            )

        }
        result << fields
        return result*/
    }

    static String removeDiacritics(String val) {
        return Normalizer
                .normalize(val, Normalizer.Form.NFD)
                .replaceAll(/\p{InCombiningDiacriticalMarks}+/, '')
    }
}