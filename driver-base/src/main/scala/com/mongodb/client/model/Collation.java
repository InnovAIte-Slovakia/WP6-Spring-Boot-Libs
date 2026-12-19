package com.mongodb.client.model;

public class Collation {
    public String locale;

    public static class CollationBuilder{
        String locale;
        public CollationBuilder locale(String s) {
            locale = s;
            return this;

        }

        public Collation build(){
            Collation c = new Collation();
            c.locale = this.locale;
            return c;
        }
    }

    public static CollationBuilder builder(){
        return new CollationBuilder();
    }

}
