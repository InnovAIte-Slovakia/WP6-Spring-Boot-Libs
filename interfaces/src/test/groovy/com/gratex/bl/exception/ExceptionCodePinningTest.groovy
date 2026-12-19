// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.exception

import com.gratex.bl.exception.code.ApplicationExceptions
import com.gratex.bl.exception.code.AuthenticationExceptions
import com.gratex.bl.exception.code.InfrastructureExceptions
import com.gratex.bl.exception.code.ValidationExceptions
import com.gratex.bl.exception.code.WorkflowExceptions
import com.gratex.bl.repository.type.LocalizedString
import groovy.transform.CompileStatic
import jakarta.servlet.http.HttpServletResponse
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource

import java.util.stream.Stream

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for the exception-code hierarchy: the {@link ClientExceptionCode} and
 * {@link ServerExceptionCode} marker interfaces, every enum under {@code com.gratex.bl.exception.code},
 * and {@link InlineExceptionCode}.
 *
 * Written as the behavior safety net for the Groovy-to-Java rewrite of this package.
 *
 * These tests pin behavior only: the generated {@code code}, the HTTP status, and the structural
 * shape of the message (non-empty text, substitution-marker presence, localization keys).
 * Message prose and translations are content and are deliberately not asserted; probe and inline
 * inputs use test-owned text, so a copy edit cannot turn this suite red.
 *
 * QUIRK-marked tests record non-obvious but established behavior; they are not bug claims and
 * change only with a deliberate production change.
 */
@CompileStatic
class ExceptionCodePinningTest {

    // =====================================================================
    // ClientExceptionCode / ServerExceptionCode marker defaults
    // =====================================================================

    @Test
    void clientMarkerDefaultsToBadRequest() {
        assertEquals(HttpServletResponse.SC_BAD_REQUEST, ClientExceptionCode.DEFAULT_RESPONSE_CODE)
    }

    @Test
    void serverMarkerDefaultsToInternalServerError() {
        assertEquals(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, ServerExceptionCode.DEFAULT_RESPONSE_CODE)
    }

    @Test
    void codeEnumsImplementTheMatchingMarker() {
        assertTrue(ApplicationExceptions.EVENT_NOT_FINISHED instanceof ClientExceptionCode)
        assertTrue(AuthenticationExceptions.BAD_CREDENTIALS instanceof ClientExceptionCode)
        assertTrue(ValidationExceptions.INVALID_ARGUMENT instanceof ClientExceptionCode)
        assertTrue(WorkflowExceptions.WF_ACTION_UNAVAILABLE instanceof ClientExceptionCode)
        assertTrue(InfrastructureExceptions.GENERIC_INFRA_ERROR instanceof ServerExceptionCode)
    }

    // =====================================================================
    // code/* enum values: name-derived code + HTTP status
    // =====================================================================

    @ParameterizedTest(name = '{0} -> {1}')
    @MethodSource('clientCodeStatusCases')
    void clientCodeEnumValueExposesExpectedStatus(ExceptionCode code, int expectedStatus) {
        assertEquals(expectedStatus, code.responseCode)
    }

    @ParameterizedTest(name = '{0} -> {1}')
    @MethodSource('serverCodeStatusCases')
    void serverCodeEnumValueExposesExpectedStatus(ExceptionCode code, int expectedStatus) {
        assertEquals(expectedStatus, code.responseCode)
    }

    @Test
    void everyCodeEnumValueCarriesClassSimpleNameAndConstantName() {
        List<Class<?>> types = [
                ApplicationExceptions,
                AuthenticationExceptions,
                ValidationExceptions,
                WorkflowExceptions,
                InfrastructureExceptions
        ] as List<Class<?>>

        for (Class<?> type : types) {
            for (Object constant : type.enumConstants) {
                ExceptionCode code = (ExceptionCode) constant
                assertEquals(type.simpleName + '.' + code.name(), code.code)
            }
        }
    }

    @Test
    void everyCodeEnumValueCarriesANonEmptyDefaultMessage() {
        List<Class<?>> types = [
                ApplicationExceptions,
                AuthenticationExceptions,
                ValidationExceptions,
                WorkflowExceptions,
                InfrastructureExceptions
        ] as List<Class<?>>

        for (Class<?> type : types) {
            for (Object constant : type.enumConstants) {
                ExceptionCode code = (ExceptionCode) constant
                assertTrue(code.message != null, type.simpleName + '.' + code.name() + ' has no message')
                assertTrue(code.message.text != null && !code.message.text.isEmpty(),
                        type.simpleName + '.' + code.name() + ' has an empty default message')
            }
        }
    }

    @Test
    void validationCodeExposesAnArgumentMarkerAndLocalizationKeys() {
        LocalizedString message = ValidationExceptions.INVALID_ARGUMENT.message

        assertTrue(message.text.contains('{0}'), 'template lost its {0} argument marker')
        assertEquals(['sk', 'cs'] as Set, message.localized.keySet())
        assertTrue(message.localized.values().every { String value -> value != null && !value.isEmpty() },
                'localized message contains an empty translation')
    }

    // =====================================================================
    // InlineExceptionCode
    // =====================================================================

    @Test
    void inlineCodeFromTextDefaultsToBadRequestAndNullCode() {
        ExceptionCode code = InlineExceptionCode.exceptionCode('boom')

        assertEquals('boom', code.message.text)
        assertNull(code.message.localized)
        assertNull(code.code)
        assertNull(code.name())
        assertEquals(HttpServletResponse.SC_BAD_REQUEST, code.responseCode)
    }

    @Test
    void inlineCodeFromTextKeepsExplicitCodeAndStatus() {
        ExceptionCode code = InlineExceptionCode.exceptionCode('boom', 'MY.CODE', HttpServletResponse.SC_CONFLICT)

        assertEquals('MY.CODE', code.code)
        assertEquals('MY.CODE', code.name())
        assertEquals(HttpServletResponse.SC_CONFLICT, code.responseCode)
    }

    @Test
    void inlineCodeFromMapKeepsLocalizationAndNullText() {
        ExceptionCode code = InlineExceptionCode.exceptionCode([sk: 'bum'])

        assertEquals([sk: 'bum'], code.message.localized)
        assertNull(code.message.text)
        assertNull(code.code)
        assertEquals(HttpServletResponse.SC_BAD_REQUEST, code.responseCode)
    }

    @Test
    void inlineCodeFromLocalizedStringUsesTheSameInstance() {
        LocalizedString localized = new LocalizedString('boom', [sk: 'bum'])

        ExceptionCode code = InlineExceptionCode.exceptionCode(localized, 'MY.CODE', HttpServletResponse.SC_FORBIDDEN)

        assertSame(localized, code.message)
        assertEquals('MY.CODE', code.code)
        assertEquals(HttpServletResponse.SC_FORBIDDEN, code.responseCode)
    }

    // =====================================================================
    // local fixtures
    // =====================================================================

    private static Stream<Arguments> clientCodeStatusCases() {
        Stream.of(
                Arguments.of(ApplicationExceptions.EVENT_NOT_FINISHED, HttpServletResponse.SC_REQUEST_TIMEOUT),
                Arguments.of(ApplicationExceptions.STALE_CHECK_ERROR, HttpServletResponse.SC_CONFLICT),
                Arguments.of(ApplicationExceptions.RESOURCE_NOT_FOUND, HttpServletResponse.SC_NOT_FOUND),
                Arguments.of(ApplicationExceptions.METHOD_NOT_ALLOWED, HttpServletResponse.SC_METHOD_NOT_ALLOWED),
                Arguments.of(ApplicationExceptions.ENTITY_NOT_FOUND, HttpServletResponse.SC_INTERNAL_SERVER_ERROR),
                Arguments.of(ApplicationExceptions.INSUFFICIENT_PRIVILEGES, HttpServletResponse.SC_FORBIDDEN),
                Arguments.of(ApplicationExceptions.CURRENT_USER_MISSING_DB, HttpServletResponse.SC_FORBIDDEN),
                Arguments.of(ApplicationExceptions.CURRENT_USER_MISSING_CACHE, HttpServletResponse.SC_FORBIDDEN),
                Arguments.of(ApplicationExceptions.TENANT_NOT_ALLOWED, HttpServletResponse.SC_FORBIDDEN),
                Arguments.of(ApplicationExceptions.TENANT_REQUIRED, HttpServletResponse.SC_FORBIDDEN),
                Arguments.of(ApplicationExceptions.INTERNAL_VALIDATION_ERROR, HttpServletResponse.SC_BAD_REQUEST),
                Arguments.of(ApplicationExceptions.RQL_EXCEPTION, HttpServletResponse.SC_BAD_REQUEST),
                Arguments.of(ApplicationExceptions.BAD_FORMAT_REVISIONID, HttpServletResponse.SC_BAD_REQUEST),
                Arguments.of(ApplicationExceptions.RQL_NOT_ALLOWED_OPERATOR, HttpServletResponse.SC_BAD_REQUEST),
                Arguments.of(ApplicationExceptions.RQL_NOT_ALLOWED_COMBINATION, HttpServletResponse.SC_BAD_REQUEST),
                Arguments.of(ApplicationExceptions.RQL_MIN_CHARS_EXCEPTION, HttpServletResponse.SC_BAD_REQUEST),
                Arguments.of(ApplicationExceptions.EMPTY_CONTROLLER_PERMISSION, HttpServletResponse.SC_FORBIDDEN),
                Arguments.of(AuthenticationExceptions.BAD_CREDENTIALS, HttpServletResponse.SC_UNAUTHORIZED),
                Arguments.of(AuthenticationExceptions.INVALID_TOKEN, HttpServletResponse.SC_UNAUTHORIZED),
                Arguments.of(AuthenticationExceptions.USER_MUST_CHANGE_PASSWORD, HttpServletResponse.SC_UNAUTHORIZED),
                Arguments.of(ValidationExceptions.LANGUAGE_NOT_ALLOWED, HttpServletResponse.SC_BAD_REQUEST),
                Arguments.of(ValidationExceptions.SCHEMA_VALIDATION_ERROR, HttpServletResponse.SC_BAD_REQUEST),
                Arguments.of(ValidationExceptions.SCHEMA_SERVER_VALIDATION_ERROR, HttpServletResponse.SC_INTERNAL_SERVER_ERROR),
                Arguments.of(ValidationExceptions.MODEL_VALIDATION_ERROR, HttpServletResponse.SC_BAD_REQUEST),
                Arguments.of(ValidationExceptions.INSUFFICIENT_RIGHTS, HttpServletResponse.SC_BAD_REQUEST),
                Arguments.of(ValidationExceptions.CONVERSION_VALIDATION_ERROR, HttpServletResponse.SC_BAD_REQUEST),
                Arguments.of(ValidationExceptions.INVALID_ARGUMENT, HttpServletResponse.SC_BAD_REQUEST),
                Arguments.of(ValidationExceptions.REQUIRED_ARGUMENT, HttpServletResponse.SC_BAD_REQUEST),
                Arguments.of(ValidationExceptions.VERSION_INTERVAL_ERROR, HttpServletResponse.SC_UNPROCESSABLE_CONTENT),
                Arguments.of(ValidationExceptions.RQL_VALIDATION_ERROR, HttpServletResponse.SC_BAD_REQUEST),
                Arguments.of(ValidationExceptions.RQL_REQUIRED_PROPERTY_ERROR, HttpServletResponse.SC_BAD_REQUEST),
                Arguments.of(ValidationExceptions.MODEL_UNWANTED_PROPERTY_ERROR, HttpServletResponse.SC_BAD_REQUEST),
                Arguments.of(ValidationExceptions.MODEL_REQUIRED_PROPERTY_ERROR, HttpServletResponse.SC_BAD_REQUEST),
                Arguments.of(ValidationExceptions.MODEL_DUPLICATE_ITEM_ERROR, HttpServletResponse.SC_BAD_REQUEST),
                Arguments.of(ValidationExceptions.UNIQUE_INTEGRITY_ERROR, HttpServletResponse.SC_BAD_REQUEST),
                Arguments.of(ValidationExceptions.FILE_NAME_TOO_LONG, HttpServletResponse.SC_BAD_REQUEST),
                Arguments.of(ValidationExceptions.REFERENTIAL_INTEGRITY_ERROR, HttpServletResponse.SC_BAD_REQUEST),
                Arguments.of(ValidationExceptions.REFERENCE_NOT_FOUND, HttpServletResponse.SC_BAD_REQUEST),
                Arguments.of(WorkflowExceptions.WF_COMPONENT_MISSING, HttpServletResponse.SC_BAD_REQUEST),
                Arguments.of(WorkflowExceptions.WF_START_UNAVAILABLE, HttpServletResponse.SC_BAD_REQUEST),
                Arguments.of(WorkflowExceptions.WF_ACTION_UNAVAILABLE, HttpServletResponse.SC_BAD_REQUEST),
                Arguments.of(WorkflowExceptions.WF_STATE_UNAVAILABLE, HttpServletResponse.SC_BAD_REQUEST)
        )
    }

    private static Stream<Arguments> serverCodeStatusCases() {
        Stream.of(
                Arguments.of(InfrastructureExceptions.GENERIC_INFRA_ERROR, HttpServletResponse.SC_INTERNAL_SERVER_ERROR),
                Arguments.of(InfrastructureExceptions.CACHE_MISSING_ITEM, HttpServletResponse.SC_INTERNAL_SERVER_ERROR),
                Arguments.of(InfrastructureExceptions.INTERNAL_DB_WRITE_ERROR, HttpServletResponse.SC_INTERNAL_SERVER_ERROR),
                Arguments.of(InfrastructureExceptions.CACHE_DUPLICATE_ITEM, HttpServletResponse.SC_INTERNAL_SERVER_ERROR),
                Arguments.of(InfrastructureExceptions.EVENT_CIRCUIT_BREAKER, HttpServletResponse.SC_INTERNAL_SERVER_ERROR),
                Arguments.of(InfrastructureExceptions.RULE_EXECUTION_ERROR, HttpServletResponse.SC_INTERNAL_SERVER_ERROR),
                Arguments.of(InfrastructureExceptions.BATCH_EXECUTION_ERROR, HttpServletResponse.SC_INTERNAL_SERVER_ERROR),
                Arguments.of(InfrastructureExceptions.PERMISSION_EXECUTION_ERROR, HttpServletResponse.SC_INTERNAL_SERVER_ERROR),
                Arguments.of(InfrastructureExceptions.MISSING_ITEM_ID_VALUE, HttpServletResponse.SC_INTERNAL_SERVER_ERROR),
                Arguments.of(InfrastructureExceptions.MISSING_ITEM_ID_PROPERTIES, HttpServletResponse.SC_INTERNAL_SERVER_ERROR),
                Arguments.of(InfrastructureExceptions.MISSING_PROPERTIES, HttpServletResponse.SC_INTERNAL_SERVER_ERROR),
                Arguments.of(InfrastructureExceptions.GROOVY_PARSER_ERROR, HttpServletResponse.SC_INTERNAL_SERVER_ERROR),
                Arguments.of(InfrastructureExceptions.DB_WRITE_ERROR, HttpServletResponse.SC_INTERNAL_SERVER_ERROR),
                Arguments.of(InfrastructureExceptions.DB_COMPENSATION_ERROR, HttpServletResponse.SC_INTERNAL_SERVER_ERROR)
        )
    }
}
