package com.gratex.otel.extension;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility class for customizing span names by substituting specific path variables
 * with their actual values while keeping others as templates.
 *
 * To add more variables to substitute, add them to the VARIABLES_TO_SUBSTITUTE set below.
 */
public class SpanNameCustomizer {
    
    private static final Pattern PATH_VARIABLE_PATTERN = Pattern.compile("\\{([^}]+)\\}");
    
    /**
     * Path variables that should be substituted with actual values.
     * Other variables will remain as templates (e.g., {id}).
     */
    private static final Set<String> VARIABLES_TO_SUBSTITUTE = new HashSet<String>() {{
        add("controller");
        add("action");
        // Add more variables here as needed
    }};
    
    /**
     * Customize the span name by substituting configured variables with actual values.
     *
     * @param method HTTP method (e.g., "GET", "POST")
     * @param pathTemplate Path template from Spring (e.g., "/api/{controller}/{id}")
     * @param actualPath Actual request path (e.g., "/api/users/123")
     * @return Customized span name (e.g., "GET /api/users/{id}")
     */
    public static String customizeSpanName(String method, String pathTemplate, String actualPath) {
        if (VARIABLES_TO_SUBSTITUTE.isEmpty()) {
            return method + " " + pathTemplate;
        }
        
        try {
            String customizedPath = substituteVariables(pathTemplate, actualPath);
            return method + " " + customizedPath;
        } catch (Exception e) {
            // If anything goes wrong, return the original template
            return method + " " + pathTemplate;
        }
    }
    
    /**
     * Substitute configured path variables with actual values from the request path.
     */
    private static String substituteVariables(String pathTemplate, String actualPath) {
        // Build a regex pattern from the template to extract actual values
        StringBuilder regexBuilder = new StringBuilder();
        Matcher templateMatcher = PATH_VARIABLE_PATTERN.matcher(pathTemplate);
        
        int lastEnd = 0;
        int groupIndex = 0;
        String[] variableNames = new String[20]; // Support up to 20 path variables
        
        while (templateMatcher.find()) {
            // Add the literal part before this variable
            String literalPart = pathTemplate.substring(lastEnd, templateMatcher.start());
            regexBuilder.append(Pattern.quote(literalPart));
            
            // Add a capture group for this variable
            regexBuilder.append("([^/]+)");
            variableNames[groupIndex++] = templateMatcher.group(1);
            
            lastEnd = templateMatcher.end();
        }
        
        // Add the remaining literal part
        regexBuilder.append(Pattern.quote(pathTemplate.substring(lastEnd)));
        
        // Match the actual path against the pattern
        Pattern pattern = Pattern.compile(regexBuilder.toString());
        Matcher pathMatcher = pattern.matcher(actualPath);
        
        if (!pathMatcher.matches()) {
            // If the pattern doesn't match, return the original template
            return pathTemplate;
        }
        
        // Substitute variables that are configured to be substituted
        String result = pathTemplate;
        for (int i = 0; i < groupIndex; i++) {
            String varName = variableNames[i];
            if (VARIABLES_TO_SUBSTITUTE.contains(varName)) {
                String actualValue = pathMatcher.group(i + 1);
                result = result.replace("{" + varName + "}", actualValue);
            }
        }
        
        return result;
    }
}
