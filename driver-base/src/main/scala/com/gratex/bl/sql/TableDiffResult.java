package com.gratex.bl.sql;

import java.util.Set;

public interface TableDiffResult {

    Set<String> inserted();
    Set<String> updated();
    Set<String> deleted();

}
