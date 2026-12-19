package com.gratex.bl.xlsx;

import org.apache.poi.ss.usermodel.Row;

public interface DynamicRow {
    String rowId = "xslx.stream.dynamicRow";

    void apply(Row row);
}
