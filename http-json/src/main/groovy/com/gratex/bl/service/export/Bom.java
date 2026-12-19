package com.gratex.bl.service.export;

import java.io.IOException;
import java.io.OutputStream;

public class Bom {

    private static final byte[] bom = new byte[] { (byte)0xEF, (byte)0xBB, (byte)0xBF };

    public static void write(OutputStream os)throws IOException {
        os.write(bom);
    }
}
