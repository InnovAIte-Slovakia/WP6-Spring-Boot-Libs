// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util

import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import org.yaml.snakeyaml.error.YAMLException

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.util.stream.Stream

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for {@link YamlUtils}.
 *
 * Every test records the OBSERVED contract of the current implementation. QUIRK-marked tests
 * document non-obvious but established behavior that must survive a rewrite unchanged; they are
 * not bug claims and change only with a deliberate production behavior change.
 *
 * Organized in member order. All fixtures are local so the suite stays self-contained and
 * deterministic.
 */
@CompileStatic
class YamlUtilsTest {

    // =====================================================================
    // toYaml
    // =====================================================================

    @Test
    void toYamlOfNullIsAnEmptyString() {
        assertEquals('', YamlUtils.toYaml(null))
    }

    /**
     * QUIRK: an empty map is dumped as an indented flow mapping rather than an empty document;
     * verified at runtime.
     */
    @Test
    void toYamlOfAnEmptyMapIsAnEmptyFlowMapping() {
        assertEquals('{\n  }\n', YamlUtils.toYaml(map()))
    }

    @Test
    void toYamlWritesBlockStyleInInsertionOrderWithoutADocumentStartMarker() {
        String yaml = YamlUtils.toYaml(map('b', 2, 'a', 1))

        assertEquals('b: 2\na: 1\n', yaml)
        assertFalse(yaml.startsWith('---'))
    }

    @Test
    void toYamlWritesScalarsAndNullValues() {
        assertEquals('name: x\nn: 3\nok: true\nnone: null\n',
                YamlUtils.toYaml(map('name', 'x', 'n', 3, 'ok', true, 'none', null)))
    }

    @Test
    void toYamlNestsMapsAndLists() {
        assertEquals('outer:\n  inner: v\nlist:\n- 1\n- 2\n',
                YamlUtils.toYaml(map('outer', map('inner', 'v'), 'list', [1, 2])))
    }

    @Test
    void toYamlQuotesValuesThatWouldOtherwiseParseAsStructuredText() {
        assertEquals("s: 'a: b'\n", YamlUtils.toYaml(map('s', 'a: b')))
    }

    @Test
    void toYamlRendersJavaTimeValuesAsUntaggedIsoStrings() {
        Map<String, Object> data = map(
                'dt', LocalDateTime.of(2024, 1, 2, 3, 4, 5),
                'd', LocalDate.of(2024, 1, 2),
                't', LocalTime.of(3, 4, 5),
                'odt', OffsetDateTime.of(2024, 1, 2, 3, 4, 5, 0, ZoneOffset.ofHours(2)),
                'zdt', ZonedDateTime.of(2024, 1, 2, 3, 4, 5, 0, ZoneId.of('Europe/Prague')))

        String yaml = YamlUtils.toYaml(data)

        assertFalse(yaml.contains('!!'))
        Map<String, Object> parsed = YamlUtils.fromYaml(yaml)
        assertEquals('2024-01-02T03:04:05', parsed.get('dt'))
        assertEquals('2024-01-02', parsed.get('d'))
        assertEquals('03:04:05', parsed.get('t'))
        assertEquals('2024-01-02T03:04:05+02:00', parsed.get('odt'))
        assertEquals('2024-01-02T03:04:05+01:00[Europe/Prague]', parsed.get('zdt'))
    }

    // =====================================================================
    // fromYaml
    // =====================================================================

    @ParameterizedTest(name = '{0}')
    @MethodSource('blankYamlCases')
    void fromYamlOfBlankInputIsAnEmptyMap(String name, String yamlText) {
        assertEquals(map(), YamlUtils.fromYaml(yamlText))
    }

    @ParameterizedTest(name = '{0}')
    @MethodSource('nonMapYamlCases')
    void fromYamlOfANonMapDocumentIsAnEmptyMap(String name, String yamlText) {
        assertEquals(map(), YamlUtils.fromYaml(yamlText))
    }

    @Test
    void fromYamlParsesScalarsToTheirNaturalTypes() {
        Map<String, Object> parsed = YamlUtils.fromYaml('n: 3\nf: 1.5\nbig: 9999999999\nflag: true')

        assertEquals(map('n', 3, 'f', 1.5d, 'big', 9999999999L, 'flag', true), parsed)
    }

    @Test
    void fromYamlParsesNestedMapsAndLists() {
        Map<String, Object> parsed = YamlUtils.fromYaml('outer:\n  inner: v\nlist:\n  - 1\n  - 2')

        assertEquals(map('outer', map('inner', 'v'), 'list', [1, 2]), parsed)
    }

    @Test
    void fromYamlThrowsYamlExceptionForMalformedInput() {
        YAMLException ex = assertThrows(YAMLException) { YamlUtils.fromYaml('a: [') }

        assertTrue(ex.message.contains('a: ['))
    }

    /**
     * QUIRK: toYaml/fromYaml is not symmetric for {@code java.time} values: they are serialized
     * as ISO-8601 strings and come back as plain String, not as the original temporal type;
     * verified at runtime.
     */
    @Test
    void fromYamlOfSerializedJavaTimeValuesReturnsPlainStrings() {
        Map<String, Object> parsed = YamlUtils.fromYaml(
                YamlUtils.toYaml(map('d', LocalDate.of(2024, 1, 2))))

        assertEquals('2024-01-02', parsed.get('d'))
    }

    // =====================================================================
    // local fixtures
    // =====================================================================

    private static Map<String, Object> map(Object... pairs) {
        Map<String, Object> result = new LinkedHashMap<String, Object>()
        for (int i = 0; i < pairs.length; i += 2) {
            result.put((String) pairs[i], pairs[i + 1])
        }
        result
    }

    private static Stream<Arguments> blankYamlCases() {
        Stream.of(
                Arguments.of('null', null),
                Arguments.of('empty string', ''),
                Arguments.of('spaces', '   '),
                Arguments.of('newline and tab', '\n\t')
        )
    }

    private static Stream<Arguments> nonMapYamlCases() {
        Stream.of(
                Arguments.of('null document', 'null'),
                Arguments.of('tilde document', '~'),
                Arguments.of('scalar document', 'abc'),
                Arguments.of('sequence document', '- a\n- b'),
                Arguments.of('empty document', '---')
        )
    }
}
