package com.gratex.bl.repository

import groovy.transform.CompileStatic

import java.sql.Connection

@CompileStatic
interface DdlInit {

    void init(Connection connection)

}