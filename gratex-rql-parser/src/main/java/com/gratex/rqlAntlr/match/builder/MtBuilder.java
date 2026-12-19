package com.gratex.rqlAntlr.match.builder;

import com.gratex.rqlAntlr.match.MtNode;

public interface MtBuilder<T> {

    T create(MtNode n, String nm);

    void addProperty(T o, String name, Object value);
}
