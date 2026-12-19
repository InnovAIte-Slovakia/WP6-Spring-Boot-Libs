package com.gratex.bl.config

import groovy.transform.CompileStatic

@CompileStatic
class SequencerLeaseRangeConfig {
    Map<String,Integer> leaseRangeSizes

    SequencerLeaseRangeConfig(Map<String, Integer> leaseRangeSizes) {
        this.leaseRangeSizes = leaseRangeSizes
    }
}
