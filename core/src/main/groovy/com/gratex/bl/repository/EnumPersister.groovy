package com.gratex.bl.repository

import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic

@CompileStatic
interface EnumPersister {

    void save(String name, List<MapExt> data)

}