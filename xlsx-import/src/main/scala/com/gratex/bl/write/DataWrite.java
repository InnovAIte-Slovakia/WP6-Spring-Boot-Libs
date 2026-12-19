package com.gratex.bl.write;

import java.io.Closeable;
import java.util.List;

public interface DataWrite extends Closeable {

    void header(String name, List<HeaderColumn> data);

    void write(List<Object> data);

}
