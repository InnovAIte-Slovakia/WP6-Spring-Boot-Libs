package com.gratex.bl.dms.fs

// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

import groovy.transform.CompileStatic
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource

import java.nio.file.Files
import java.nio.file.Path
import java.util.stream.Stream

import static org.junit.jupiter.api.Assertions.*

/**
 * Behavior-pinning tests for {@link HashUtils}.
 *
 * The expected values are published SHA-256 reference vectors, not values recomputed at runtime,
 * so a change of algorithm, buffer handling or hex encoding is detected.
 */
@CompileStatic
class HashUtilsTest {

    static final String EMPTY = 'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855'
    static final String ABC = 'ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad'
    static final String A1024 = '2edc986847e209b4016e141a6dc8716d3207350f416969382d431539bf292e4a'
    static final String A1025 = '4a82297889eb505cf6b5cbdf69977afab4632d6557539782f657bd7dc78091a5'

    Path tmp

    @BeforeEach
    void setUp(@TempDir Path dir) {
        tmp = dir
    }

    @ParameterizedTest(name = '{0}')
    @MethodSource('referenceVectors')
    void computeMatchesTheReferenceDigest(String name, byte[] content, String expected) {
        File file = write(name.replace(' ', '-') + '.bin', content)

        assertEquals(expected, HashUtils.compute(file))
    }

    @Test
    void computeOfAMissingFileThrowsRuntimeExceptionWithFileNotFoundCause() {
        RuntimeException thrown = assertThrows(RuntimeException) {
            HashUtils.compute(tmp.resolve('missing.bin').toFile())
        }

        assertInstanceOf(FileNotFoundException, thrown.cause)
        assertTrue(thrown.message.contains('missing.bin'))
    }

    static Stream<Arguments> referenceVectors() {
        Stream.of(
                Arguments.of('empty file', new byte[0], EMPTY),
                Arguments.of('abc', 'abc'.getBytes('UTF-8'), ABC),
                Arguments.of('1024 bytes', ('a' * 1024).getBytes('UTF-8'), A1024),
                Arguments.of('1025 bytes', ('a' * 1025).getBytes('UTF-8'), A1025)
        )
    }

    private File write(String name, byte[] content) {
        Path path = tmp.resolve(name)
        Files.write(path, content)
        path.toFile()
    }
}
