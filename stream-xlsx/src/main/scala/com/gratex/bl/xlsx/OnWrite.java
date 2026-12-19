package com.gratex.bl.xlsx;

import java.io.OutputStream;

public interface OnWrite extends AutoCloseable{

    OutputStream stream() throws Exception;

    void write(OutputStream os) throws Exception;

}
