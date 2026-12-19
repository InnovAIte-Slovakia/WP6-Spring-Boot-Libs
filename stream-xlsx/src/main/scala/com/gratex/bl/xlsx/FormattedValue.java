package com.gratex.bl.xlsx;

public interface FormattedValue {

    String format();

    Object value();

    static FormattedValue create(final String f, final Object v){
        return new FormattedValue() {
            @Override
            public String format() {
                return f;
            }
            @Override
            public Object value() {
                return v;
            }
        };
    }

}
