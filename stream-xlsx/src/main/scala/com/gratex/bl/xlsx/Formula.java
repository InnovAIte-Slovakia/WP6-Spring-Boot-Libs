package com.gratex.bl.xlsx;

@FunctionalInterface
public interface Formula {

    String formula(String sheet, int row, int coll);

}
