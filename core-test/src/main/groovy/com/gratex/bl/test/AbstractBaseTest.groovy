package com.gratex.bl.test

import groovy.transform.CompileStatic
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInfo
import org.junit.jupiter.params.ParameterizedTest

import java.util.concurrent.atomic.AtomicLong

@CompileStatic
class AbstractBaseTest {
    static AtomicLong testCounter = new AtomicLong(0)
    static long totalTestCount = 0

    @AfterEach
    void incTestCounter() {
        testCounter.incrementAndGet()
    }

    @BeforeAll
    static void detectTotalTests(TestInfo testInfo) {
        // Get the actual child class that is currently running
        Class<?> childClass = testInfo.getTestClass().orElse(null)

        if (childClass != null) {
            totalTestCount = Arrays.stream(childClass.getDeclaredMethods())
                    .filter(m -> m.isAnnotationPresent(Test.class) ||
                            m.isAnnotationPresent(ParameterizedTest.class))
                    .count()
        }
    }

    static boolean allTestRun() {
        return testCounter.get() == totalTestCount
    }

    static File getSnapshotRoot(Class cls) {
        return getSnapshotRoot ( cls.simpleName)
    }

    static File getSnapshotRoot(String folderName) {
        return new File("src/test/resources/snapshot/", folderName)
    }

}
