// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static com.gratex.bl.dsl.DslFactory.string
import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for the PostgreSQL {@link SqlQueryUtils} subclass: retry detection,
 * equality rendering, column-name resolution and temporary-table naming.
 *
 * QUIRK-marked tests record non-obvious but established behavior; they are not bug claims and
 * change only with a deliberate production change.
 *
 * Organized in member order.
 */
@CompileStatic
class SqlQueryUtilsTest {

    // =====================================================================
    // isDbRetryException
    // =====================================================================

    @Test
    void isDbRetryExceptionRecognizesADeadlockMessage() {
        assertTrue(SqlQueryUtils.isDbRetryException(new RuntimeException('deadlock detected')))
        assertTrue(SqlQueryUtils.isDbRetryException(new RuntimeException('ERROR: deadlock found')))
    }

    @Test
    void isDbRetryExceptionIsFalseForOtherMessages() {
        assertFalse(SqlQueryUtils.isDbRetryException(new RuntimeException('connection reset')))
    }

    @Test
    void isDbRetryExceptionIsFalseForANullMessage() {
        assertFalse(SqlQueryUtils.isDbRetryException(new RuntimeException((String) null)))
    }

    /**
     * QUIRK: the check is a case-sensitive indexOf, so "Deadlock" is not recognized.
     */
    @Test
    void isDbRetryExceptionIsCaseSensitive() {
        assertFalse(SqlQueryUtils.isDbRetryException(new RuntimeException('Deadlock detected')))
    }

    // =====================================================================
    // stringEqualOrNull
    // =====================================================================

    @Test
    void stringEqualOrNullRendersNullAsAnIsNullPredicate() {
        assertEquals(' is null ', SqlQueryUtils.stringEqualOrNull(null))
    }

    @Test
    void stringEqualOrNullRendersAValueAsAnEqualityPredicate() {
        assertEquals(" = 'abc' ", SqlQueryUtils.stringEqualOrNull('abc'))
        assertEquals(" = '' ", SqlQueryUtils.stringEqualOrNull(''))
    }

    // =====================================================================
    // specificName
    // =====================================================================

    @Test
    void specificNameReturnsTheColumnNameOfAProperty() {
        DslProperty property = string().columnName('PROP_COL')

        assertEquals('PROP_COL', SqlQueryUtils.specificName('prop', property))
    }

    @Test
    void specificNameKeepsATwoLetterNameOfALocalizedProperty() {
        DslProperty property = string().localized().columnName('TITLE_COL')

        assertEquals('sk', SqlQueryUtils.specificName('sk', property))
    }

    @Test
    void specificNameReturnsTheColumnNameOfALocalizedPropertyWithALongerName() {
        DslProperty property = string().localized().columnName('TITLE_COL')

        assertEquals('TITLE_COL', SqlQueryUtils.specificName('eng', property))
    }

    @Test
    void specificNameReturnsTheNameWhenAPropertyHasNoColumnName() {
        DslProperty property = string()

        assertEquals('prop', SqlQueryUtils.specificName('prop', property))
    }

    @Test
    void specificNameReturnsTheColumnNameOfAnObject() {
        DslObject object = new DslObject()
        object.columnName = 'OBJ_COL'

        assertEquals('OBJ_COL', SqlQueryUtils.specificName('obj', object))
    }

    @Test
    void specificNameReturnsTheNameWhenAnObjectHasNoColumnName() {
        DslObject object = new DslObject()

        assertEquals('obj', SqlQueryUtils.specificName('obj', object))
    }

    @Test
    void specificNameReturnsTheNameWithoutAModelItem() {
        assertEquals('prop', SqlQueryUtils.specificName('prop', null))
    }

    // =====================================================================
    // tempTableName
    // =====================================================================

    @Test
    void tempTableNameUsesTheHardcodedDatabaseNameAndThreadId() {
        long threadId = Thread.currentThread().id

        assertEquals('"tmpX_myDb_' + threadId + '"', SqlQueryUtils.tempTableName('X'))
    }

    @Test
    void tempTableNameKeepsTheBaseNameVerbatim() {
        long threadId = Thread.currentThread().id

        assertEquals('"tmpproject_rows_myDb_' + threadId + '"', SqlQueryUtils.tempTableName('project_rows'))
    }
}
