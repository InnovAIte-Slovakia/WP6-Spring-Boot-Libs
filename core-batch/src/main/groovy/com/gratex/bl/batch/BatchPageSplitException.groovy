package com.gratex.bl.batch

import groovy.transform.CompileStatic

@CompileStatic
class BatchPageSplitException extends RuntimeException {
    BatchPageSplitException(String message) {
        super(message)
    }
}
