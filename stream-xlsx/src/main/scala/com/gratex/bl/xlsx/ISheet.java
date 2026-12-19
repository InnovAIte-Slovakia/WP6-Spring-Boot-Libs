package com.gratex.bl.xlsx;

import java.util.Map;

public interface ISheet {

    void add(String type, Map<String, ? extends Object> data);

}
