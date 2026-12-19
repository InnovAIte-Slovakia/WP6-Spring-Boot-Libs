// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util


import com.gratex.bl.repository.type.LocalizedString
import groovy.transform.CompileStatic

@CompileStatic
class LocalizationUtils {

    static String name(String s){
        def sb = new StringBuffer()
        for(int i = 0; i< s.length(); i++){
            def c = s.charAt(i)
            if(i == 0){
                sb.append( Character.toUpperCase(c) )
            }else {
                if(Character.isUpperCase(c)){
                    sb.append(' ').append(Character.toLowerCase(c))
                }else {
                    sb.append(c)
                }
            }
        }
        sb.toString()
    }

    static String translate(Collection<String> resourceBundles, String translationId, Locale locale) {

        if (resourceBundles == null)
            return translationId

        for (resourceBundle in resourceBundles) {
            ResourceBundle bundle = ResourceBundle.getBundle(resourceBundle, locale, new ResourceBundleUTF8Control())

            if (bundle.containsKey(translationId))
                return bundle.getString(translationId)

            String[] split = translationId.split('\\.')
            if ( split.length > 1) {
                List s = split.toList()
                for ( int i = split.length-1; i > 0; i--) {
                    List first = s.subList(0,i)
                    String full1 = first.join('.')
                    String result

                    if (bundle.containsKey(full1))
                        result = bundle.getString(full1)
                    String short1 = split[i]
                    if (result == null && bundle.containsKey(short1))
                        result = bundle.getString(short1)

                    if ( result != null && i+1 < split.length) {

                        List second = s.subList(i+1,split.length)
                        String full2 = second.join('.')
                        if (bundle.containsKey(full2))
                            return result + '-' + bundle.getString(full2)
                        String short2 = split[split.length-1]
                        if (bundle.containsKey(short2))
                            return result + '-' + bundle.getString(short2)

                        return result
                    }

                    if ( result != null )
                        return result

                }
            }
        }
        return translationId
    }

    static void translateAll(Collection<String> resourceBundles, Map<String,Map> translationIds, Collection<String> localeCodes) {
        Collection<Locale> locales = localeCodes.collect (it -> Locale.forLanguageTag(it) )
        for (entry in translationIds) {
            String translationId = entry.key
            LocalizedString fallback = (LocalizedString)entry.value.get('name')
            LocalizedString ls

            if (locales.size() == 1) {
                String resVal = translate(resourceBundles, translationId, locales.first())
                ls = resVal != null ? new LocalizedString(resVal) : fallback
            } else {
                Map<String, String> transMap = locales.collectEntries(tr -> {
                    String resVal = translate(resourceBundles, translationId, tr)
                    [tr.toLanguageTag(), resVal ?: fallback.findValue(tr)]
                })
                ls = new LocalizedString(transMap)
            }

            entry.value.name = ls
        }
    }

}
