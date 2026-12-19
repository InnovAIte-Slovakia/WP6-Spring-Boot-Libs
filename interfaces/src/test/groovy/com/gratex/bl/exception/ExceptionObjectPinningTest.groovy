// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.exception

import com.fasterxml.jackson.databind.ObjectMapper
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.MethodSource
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ProblemDetail
import org.springframework.web.ErrorResponse

import java.util.stream.Stream

import static org.junit.jupiter.api.Assertions.*

/**
 * Behavior-pinning tests for {@link FrameworkException}, {@link ExceptionObject},
 * {@link ResponsePayloadException}, and {@link AdditionalInfoException}: the payload a client sees
 * for a failed request, the exception-to-payload mapping used by the REST exception handler, and
 * the extra diagnostic text collected from an exception chain.
 *
 * Written as the behavior safety net for the planned Groovy-to-Java rewrite of this package.
 *
 * These tests pin behavior only. Rendered messages are asserted through a test-owned template, so
 * production prose and translations can change without turning this suite red. The JSON shape of
 * {@link ExceptionObject} is pinned because it is the actual client contract.
 *
 * QUIRK-marked tests record non-obvious but established behavior; they are not bug claims and
 * change only with a deliberate production change.
 *
 * The private fixture throwables at the bottom are local because only this suite needs a
 * deterministic {@link ErrorResponse} and a throwable that carries additional diagnostic text.
 */
@CompileStatic
class ExceptionObjectPinningTest {

    private static final String TEST_CODE = 'Test.Code'
    private static final ObjectMapper JSON = new ObjectMapper()

    // =====================================================================
    // FrameworkException: message, cause and params
    // =====================================================================

    @Test
    void frameworkExceptionFormatsMessageAndExposesCodeAndParam() {
        FrameworkException ex = new FrameworkException(testCode(), (Throwable) null, 'bad')

        assertEquals('Value bad is invalid', ex.message)
        assertEquals(TEST_CODE, ex.code)
        assertEquals(HttpStatus.BAD_REQUEST.value(), ex.responseCode)
        assertArrayEquals(['bad'] as Object[], ex.params)
        assertNull(ex.hints)
        assertNull(ex.cause)
    }

    @Test
    void frameworkExceptionWithoutParamsHasEmptyParamArray() {
        FrameworkException ex = new FrameworkException(testCode('No arguments'))

        assertNotNull(ex.params)
        assertEquals(0, ex.params.length)
    }

    @Test
    void frameworkExceptionStoresTheCallerParamsArray() {
        Object[] params = ['a'] as Object[]

        FrameworkException ex = new FrameworkException(testCode('{0}'), (Throwable) null, params)
        params[0] = 'changed'

        assertSame(params, ex.params)
        assertEquals('changed', ex.params[0])
        assertEquals('a', ex.message)
    }

    @ParameterizedTest(name = '{0}')
    @MethodSource('messageFormatCases')
    void frameworkExceptionDelegatesFormattingToMessageFormat(String template, Object[] params, String expected) {
        FrameworkException ex = new FrameworkException(testCode(template), (Throwable) null, params)

        assertEquals(expected, ex.message)
    }

    @Test
    void frameworkExceptionKeepsTheInnerCause() {
        IllegalStateException cause = new IllegalStateException('root cause')

        FrameworkException ex = new FrameworkException(testCode(), cause, 'bad')

        assertSame(cause, ex.cause)
        assertEquals('Value bad is invalid', ex.message)
    }

    @Test
    void frameworkExceptionKeepsExplicitHintsByIdentity() {
        Map hints = [field: 'name']

        FrameworkException ex = new FrameworkException(testCode(), (Map) hints, (Throwable) null)

        assertSame(hints, ex.hints)
    }

    @Test
    void frameworkExceptionCopiesHintsFromInnerFrameworkException() {
        FrameworkException inner = new FrameworkException(
                testCode('Inner'), (Map) [field: 'name'], (Throwable) null)

        FrameworkException outer = new FrameworkException(testCode('Outer'), inner)

        assertSame(inner.hints, outer.hints)
    }

    @Test
    void frameworkExceptionKeepsExplicitHintsOverInnerHints() {
        Map hints = [source: 'outer']
        FrameworkException inner = new FrameworkException(
                testCode('Inner'), (Map) [source: 'inner'], (Throwable) null)

        FrameworkException outer = new FrameworkException(testCode('Outer'), (Map) hints, inner)

        assertSame(hints, outer.hints)
    }

    @Test
    void frameworkExceptionLeavesHintsNullForANonFrameworkInnerException() {
        FrameworkException ex = new FrameworkException(testCode('Outer'), new IllegalStateException('root'))

        assertNull(ex.hints)
    }

    /**
     * QUIRK: only hints are inherited from an inner FrameworkException; params start empty because
     * the param-copy line is disabled in production.
     */
    @Test
    void frameworkExceptionDoesNotInheritInnerParams() {
        FrameworkException inner = new FrameworkException(testCode('Inner {0}'), (Throwable) null, 'inner value')

        FrameworkException outer = new FrameworkException(testCode('Outer'), inner)

        assertSame(inner, outer.cause)
        assertEquals(0, outer.params.length)
        assertEquals('Outer', outer.message)
    }

    @Test
    void frameworkExceptionResponseCodeConstructorOverridesTheCodeStatusAndKeepsTheCause() {
        IllegalStateException cause = new IllegalStateException('root')

        FrameworkException ex = new FrameworkException(testCode(), HttpStatus.TOO_MANY_REQUESTS.value(), cause)

        assertEquals(HttpStatus.TOO_MANY_REQUESTS.value(), ex.responseCode)
        assertEquals(TEST_CODE, ex.code)
        assertSame(cause, ex.cause)
    }

    @Test
    void frameworkExceptionResponseCodeAndHintsConstructorKeepsBoth() {
        FrameworkException ex = new FrameworkException(
                testCode(), HttpStatus.CONFLICT.value(), (Map) [field: 'name'], (Throwable) null, 'bad')

        assertEquals(HttpStatus.CONFLICT.value(), ex.responseCode)
        assertEquals([field: 'name'], ex.hints)
        assertEquals('Value bad is invalid', ex.message)
    }

    @Test
    void frameworkExceptionCreateBuildsTheSameShape() {
        IllegalStateException cause = new IllegalStateException('root')

        FrameworkException ex = FrameworkException.create(
                testCode(), (Map) [field: 'name'], cause, 'bad')

        assertEquals(TEST_CODE, ex.code)
        assertEquals([field: 'name'], ex.hints)
        assertSame(cause, ex.cause)
        assertArrayEquals(['bad'] as Object[], ex.params)
        assertEquals('Value bad is invalid', ex.message)
    }

    @Test
    void frameworkExceptionToStringIncludesCodeStatusMessageAndHints() {
        FrameworkException ex = new FrameworkException(testCode(), (Throwable) null, 'bad')

        assertEquals('FrameworkException error:Test.Code '
                + 'responseCode:400 message:Value bad is invalid hints:null', ex.toString())
    }

    @ParameterizedTest(name = 'status {0} is client error {1}')
    @CsvSource([
            '399, false',
            '400, true',
            '499, true',
            '500, false'
    ])
    void frameworkExceptionIsClientErrorOnlyForFourHundredRange(int status, boolean expected) {
        FrameworkException ex = new FrameworkException(testCode(), status, (Throwable) null)

        assertEquals(expected, ex.isClientError())
    }

    @Test
    void frameworkExceptionRejectsNullCode() {
        assertThrows(IllegalArgumentException) {
            new FrameworkException((ExceptionCode) null)
        }
    }

    // =====================================================================
    // ExceptionObject: defaults, resolution and field mapping
    // =====================================================================

    @Test
    void exceptionObjectDefaultsMatchTheDocumentedPayload() {
        ExceptionObject so = new ExceptionObject()

        assertNull(so.message)
        assertEquals([], so.allMessages)
        assertNull(so.code)
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), so.status)
        assertNull(so.params)
        assertNull(so.hints)
        assertNull(so.stackTrace)
    }

    /**
     * QUIRK: with no ErrorResponse in the chain, the Throwable constructor stores -1 as the status,
     * overwriting the field default of 500.
     */
    @Test
    void exceptionObjectFromPlainThrowableStoresMinusOneStatus() {
        ExceptionObject so = new ExceptionObject(new RuntimeException('boom'), false)

        assertEquals('boom', so.message)
        assertEquals(['boom'], so.allMessages)
        assertEquals(-1, so.status)
        assertNull(so.code)
        assertNull(so.params)
        assertNull(so.hints)
        assertNull(so.stackTrace)
    }

    @Test
    void resolveStatusAndCodeUseTheNearestErrorResponseInTheChain() {
        TestErrorResponse second = new TestErrorResponse('second', HttpStatus.CONFLICT, 'second.code')
        TestErrorResponse nearest = new TestErrorResponse('nearest', HttpStatus.BAD_REQUEST, 'nearest.code', second)
        Throwable top = new RuntimeException('wrapper', nearest)

        assertEquals(HttpStatus.BAD_REQUEST.value(), ExceptionObject.resolveStatus(top))
        assertEquals('nearest.code', ExceptionObject.resolveCode(top))
    }

    @Test
    void exceptionObjectCollectsMessagesFromTheWholeCauseChain() {
        Throwable root = new IllegalStateException('root')
        Throwable middle = new RuntimeException('middle', root)
        Throwable top = new RuntimeException('top', middle)

        ExceptionObject so = new ExceptionObject(top, false)

        assertEquals('top', so.message)
        assertEquals(['top', 'middle', 'root'], so.allMessages)
    }

    @Test
    void exceptionObjectSkipsNullMessagesInTheChain() {
        Throwable top = new RuntimeException('top', new RuntimeException((String) null))

        ExceptionObject so = new ExceptionObject(top, false)

        assertEquals(['top'], so.allMessages)
    }

    @Test
    void exceptionObjectIncludesStackTraceOnlyWhenRequested() {
        ExceptionObject without = new ExceptionObject(new RuntimeException('boom'), false)
        ExceptionObject with = new ExceptionObject(new RuntimeException('boom'), true)

        assertNull(without.stackTrace)
        assertNotNull(with.stackTrace)
        assertTrue(with.stackTrace.startsWith('java.lang.RuntimeException: boom'))
    }

    @Test
    void exceptionObjectResolvesStatusAndCodeFromAnErrorResponseCause() {
        TestErrorResponse errorResponse = new TestErrorResponse('conflict body', HttpStatus.CONFLICT, 'test.conflict')
        Throwable top = new RuntimeException('wrapper', errorResponse)

        ExceptionObject so = new ExceptionObject(top, false)

        assertEquals('wrapper', so.message)
        assertEquals(['wrapper', 'conflict body'], so.allMessages)
        assertEquals(HttpStatus.CONFLICT.value(), so.status)
        assertEquals('test.conflict', so.code)
    }

    @Test
    void exceptionObjectLeavesCodeNullWhenTheErrorResponseHasNoDetailCode() {
        TestErrorResponse errorResponse = new TestErrorResponse('body', HttpStatus.CONFLICT, null)

        ExceptionObject so = new ExceptionObject(new RuntimeException('wrapper', errorResponse), false)

        assertEquals(HttpStatus.CONFLICT.value(), so.status)
        assertNull(so.code)
    }

    @Test
    void exceptionObjectFromFrameworkExceptionUsesFrameworkFields() {
        FrameworkException fw = new FrameworkException(
                testCode(), (Map) [field: 'name'], (Throwable) null, 'bad')

        ExceptionObject so = new ExceptionObject(fw, false)

        assertEquals('Value bad is invalid', so.message)
        assertEquals(HttpStatus.BAD_REQUEST.value(), so.status)
        assertSame(fw.params, so.params)
        assertSame(fw.hints, so.hints)
        assertNull(so.code)
        assertNull(so.stackTrace)
    }

    @Test
    void exceptionObjectFromFrameworkExceptionPrefersErrorResponseStatusAndCode() {
        TestErrorResponse errorResponse = new TestErrorResponse('conflict body', HttpStatus.CONFLICT, 'test.conflict')
        FrameworkException fw = new FrameworkException(testCode(), errorResponse, 'bad')

        ExceptionObject so = new ExceptionObject(fw, false)

        assertEquals(HttpStatus.CONFLICT.value(), so.status)
        assertEquals('test.conflict', so.code)
        assertEquals('Value bad is invalid', so.message)
    }

    /**
     * QUIRK: the captured stack trace starts with FrameworkException.toString rather than the
     * standard {@code class: message} header, because toString is overridden.
     */
    @Test
    void exceptionObjectFromFrameworkExceptionIncludesStackTraceOnRequest() {
        FrameworkException fw = new FrameworkException(testCode(), (Throwable) null, 'x')

        ExceptionObject so = new ExceptionObject(fw, true)

        assertNotNull(so.stackTrace)
        assertTrue(so.stackTrace.startsWith('FrameworkException error:Test.Code '
                + 'responseCode:400 message:Value x is invalid hints:null'))
    }

    /**
     * QUIRK: ExceptionObject does not override toString, so its textual form is not a rendering of
     * the payload fields.
     */
    @Test
    void exceptionObjectDoesNotOverrideToString() {
        assertEquals(Object, ExceptionObject.getMethod('toString').declaringClass)
    }

    // =====================================================================
    // ExceptionObject: serialized wire shape
    // =====================================================================

    @Test
    void exceptionObjectJsonShapeForAPlainThrowable() {
        Map<String, Object> json = toJson(new ExceptionObject(new RuntimeException('boom'), false))

        assertEquals(['message', 'allMessages', 'code', 'status', 'params', 'hints', 'stackTrace'] as Set,
                json.keySet())
        assertEquals('boom', json['message'])
        assertEquals(['boom'], json['allMessages'])
        assertNull(json['code'])
        assertEquals(-1, json['status'])
        assertNull(json['params'])
        assertNull(json['hints'])
        assertNull(json['stackTrace'])
    }

    @Test
    void exceptionObjectJsonShapeForAFrameworkException() {
        FrameworkException fw = new FrameworkException(
                testCode(), (Map) [field: 'name'], (Throwable) null, 'bad')

        Map<String, Object> json = toJson(new ExceptionObject(fw, false))

        assertEquals('Value bad is invalid', json['message'])
        assertEquals(['Value bad is invalid'], json['allMessages'])
        assertNull(json['code'])
        assertEquals(HttpStatus.BAD_REQUEST.value(), json['status'])
        assertEquals(['bad'], json['params'])
        assertEquals([field: 'name'], json['hints'])
        assertNull(json['stackTrace'])
    }

    // =====================================================================
    // ResponsePayloadException: response and toString
    // =====================================================================

    @Test
    void responsePayloadExceptionKeepsTheResponseInstance() {
        Map<String, Object> payload = [followUp: [action: 'confirm']] as Map<String, Object>

        ResponsePayloadException ex = new ResponsePayloadException(payload)

        assertSame(payload, ex.response)
    }

    @Test
    void responsePayloadExceptionToStringOfAStringIsTheString() {
        ResponsePayloadException ex = new ResponsePayloadException('payload')

        assertEquals('payload', ex.toString())
    }

    // =====================================================================
    // AdditionalInfoException: diagnostic text collection
    // =====================================================================

    @Test
    void additionalInfoResolveOfNullIsNull() {
        assertNull(AdditionalInfoException.resolve(null))
    }

    @Test
    void additionalInfoResolveOfAPlainThrowableIsNull() {
        assertNull(AdditionalInfoException.resolve(new RuntimeException('boom')))
    }

    @Test
    void additionalInfoResolveJoinsChainEntriesWithABlankLine() {
        Throwable top = new InfoException('top', 'top info', new InfoException('root', 'root info'))

        assertEquals('top info\n\nroot info', AdditionalInfoException.resolve(top))
    }

    @Test
    void additionalInfoResolveSkipsANullEntry() {
        Throwable top = new InfoException('top', null, new InfoException('root', 'root info'))

        assertEquals('root info', AdditionalInfoException.resolve(top))
    }

    @Test
    void additionalInfoResolveAppendsSuppressedAfterTheCauseChain() {
        InfoException root = new InfoException('root', 'root info')
        InfoException top = new InfoException('top', 'top info', root)
        top.addSuppressed(new InfoException('suppressed', 'suppressed info'))

        assertEquals('top info\n\nroot info\n\nsuppressed info', AdditionalInfoException.resolve(top))
    }

    // =====================================================================
    // local fixtures
    // =====================================================================

    private static ExceptionCode testCode(String template = 'Value {0} is invalid',
                                          int status = HttpStatus.BAD_REQUEST.value()) {
        return InlineExceptionCode.exceptionCode(template, TEST_CODE, status)
    }

    private static Map<String, Object> toJson(ExceptionObject error) {
        return (Map<String, Object>) JSON.convertValue(error, Map.class)
    }

    private static Stream<Arguments> messageFormatCases() {
        Stream.of(
                Arguments.of('Value {0}', ['a'] as Object[], 'Value a'),
                Arguments.of('Value {0} and {0}', ['a'] as Object[], 'Value a and a'),
                Arguments.of('Value {0} and {1}', ['a'] as Object[], 'Value a and {1}'),
                Arguments.of('Value {0}', ['a', 'b'] as Object[], 'Value a'),
                Arguments.of('Value {0}', [null] as Object[], 'Value null'),
                Arguments.of('{1}-{0}', ['a', 'b'] as Object[], 'b-a'),
                Arguments.of('Plain text', ['a'] as Object[], 'Plain text'),
                Arguments.of("It''s {0}", ['a'] as Object[], "It's a"),
                Arguments.of("It's {0}", ['a'] as Object[], 'Its {0}')
        )
    }

    /**
     * Local because only this suite needs an ErrorResponse throwable with a controlled status and
     * detail code, so status resolution can be pinned without depending on Spring internals.
     */
    @CompileStatic
    private static class TestErrorResponse extends RuntimeException implements ErrorResponse {

        HttpStatusCode resolvedStatus
        String detailCode

        TestErrorResponse(String message, HttpStatusCode resolvedStatus, String detailCode, Throwable cause = null) {
            super(message, cause)
            this.resolvedStatus = resolvedStatus
            this.detailCode = detailCode
        }

        @Override
        HttpStatusCode getStatusCode() {
            return resolvedStatus
        }

        @Override
        ProblemDetail getBody() {
            return null
        }

        @Override
        String getDetailMessageCode() {
            return detailCode
        }
    }

    /**
     * Local because only this suite needs a throwable that carries additional diagnostic text.
     */
    @CompileStatic
    private static class InfoException extends RuntimeException implements AdditionalInfoException {

        private final String info

        InfoException(String message, String info, Throwable cause = null) {
            super(message, cause)
            this.info = info
        }

        @Override
        String getAdditionalInfo() {
            return info
        }
    }
}
