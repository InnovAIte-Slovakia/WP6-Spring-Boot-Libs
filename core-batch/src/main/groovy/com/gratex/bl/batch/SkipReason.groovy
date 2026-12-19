package com.gratex.bl.batch

import groovy.transform.CompileStatic

@CompileStatic
enum SkipReason {
    EmptyEntityCursor,
    AlreadyExecuted,
    StateFailed,
    RetryLater
}