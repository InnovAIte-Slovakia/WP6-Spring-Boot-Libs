// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.database.DbNameResolver
import groovy.transform.CompileStatic
import org.bson.types.Binary
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals

/**
 * Behavior-pinning tests for {@link SqlQueryUtilsBase}: value-list rendering, placeholder
 * rendering, binary literals, table-name resolution and the expression join helper.
 *
 * QUIRK-marked tests record non-obvious but established behavior; they are not bug claims and
 * change only with a deliberate production change.
 *
 * Organized in member order. Lives in the mongo-postgresql module because it is the module that
 * consumes the base class through its {@code SqlQueryUtils} subclass.
 */
@CompileStatic
class SqlQueryUtilsBaseTest {

    // =====================================================================
    // join
    // =====================================================================

    @Test
    void joinOfAnEmptyIterableIsAnEmptyString() {
        assertEquals('', SqlQueryUtilsBase.join([]))
    }

    @Test
    void joinQuotesStringsAndSeparatesValuesWithCommas() {
        assertEquals("'a'", SqlQueryUtilsBase.join(['a']))
        assertEquals("'a','b'", SqlQueryUtilsBase.join(['a', 'b']))
    }

    @Test
    void joinRendersNumbersAndBooleansWithoutQuotes() {
        assertEquals('1,true,2.50,false', SqlQueryUtilsBase.join([1, true, new BigDecimal('2.50'), false]))
        assertEquals('7,8', SqlQueryUtilsBase.join([7L, 8L]))
    }

    @Test
    void joinRendersABinaryValueAsALowercaseHexLiteral() {
        Binary binary = new Binary([(byte) 0x0A, (byte) 0xFF] as byte[])

        assertEquals('0x0aff', SqlQueryUtilsBase.join([binary]))
    }

    /**
     * QUIRK: a null element falls into the quoting branch and is rendered as the literal 'null'.
     */
    @Test
    void joinRendersNullAsAQuotedNullString() {
        assertEquals("'null'", SqlQueryUtilsBase.join([null]))
        assertEquals("'a','null','b'", SqlQueryUtilsBase.join(['a', null, 'b']))
    }

    @Test
    void joinUsesTheIterationOrderWithoutSpaces() {
        assertEquals("1,'two',false", SqlQueryUtilsBase.join([1, 'two', false]))
    }

    // =====================================================================
    // joinParams
    // =====================================================================

    @Test
    void joinParamsOfAnEmptyIterableIsAnEmptyString() {
        assertEquals('', SqlQueryUtilsBase.joinParams('p', []))
    }

    /**
     * QUIRK: the index counter is never incremented, so every placeholder uses index 0. This is a
     * defect candidate (see the findings digest) pinned as the observed behavior.
     */
    @Test
    void joinParamsRendersOnePlaceholderPerValueUsingAlwaysIndexZero() {
        assertEquals('{p_0}', SqlQueryUtilsBase.joinParams('p', ['a']))
        assertEquals('{p_0},{p_0},{p_0}', SqlQueryUtilsBase.joinParams('p', [null, null, null]))
    }

    @Test
    void joinParamsUsesTheGivenPrefix() {
        assertEquals('{ids_0},{ids_0}', SqlQueryUtilsBase.joinParams('ids', [1, 2]))
    }

    // =====================================================================
    // binaryLiteral
    // =====================================================================

    @Test
    void binaryLiteralRendersTheLowercaseHexData() {
        Binary binary = new Binary([(byte) 0x0A, (byte) 0xFF] as byte[])

        assertEquals('0x0aff', SqlQueryUtilsBase.binaryLiteral(binary))
    }

    @Test
    void binaryLiteralOfEmptyDataIsTheBarePrefix() {
        assertEquals('0x', SqlQueryUtilsBase.binaryLiteral(new Binary(new byte[0])))
    }

    // =====================================================================
    // tableName
    // =====================================================================

    @Test
    void tableNameWithoutAResolverReturnsTheNameUnchanged() {
        DbNameResolver previous = ApplicationEnvironment.dbNameResolver
        try {
            ApplicationEnvironment.dbNameResolver = null

            assertEquals('project', SqlQueryUtilsBase.tableName('project'))
        } finally {
            ApplicationEnvironment.dbNameResolver = previous
        }
    }

    @Test
    void tableNameDelegatesToTheConfiguredResolver() {
        DbNameResolver previous = ApplicationEnvironment.dbNameResolver
        try {
            DbNameResolver resolver = { String name -> 'T_' + name } as DbNameResolver
            ApplicationEnvironment.dbNameResolver = resolver

            assertEquals('T_project', SqlQueryUtilsBase.tableName('project'))
        } finally {
            ApplicationEnvironment.dbNameResolver = previous
        }
    }

    // =====================================================================
    // exprJoin
    // =====================================================================

    @Test
    void exprJoinBuildsAnExprDocumentWithTheJoinModeValue() {
        assertEquals('[$expr:[a.b:join]]', SqlQueryUtilsBase.exprJoin('a.b').toString())
    }
}
