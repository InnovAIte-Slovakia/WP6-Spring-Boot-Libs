package com.gratex.bl.dsl

import groovy.transform.CompileStatic

@CompileStatic
enum DslCopyFlag {
    Rules, Permissions, Indexes, All, Properties, States, Actions, Events, Basic, CheckCount, Flatten
}