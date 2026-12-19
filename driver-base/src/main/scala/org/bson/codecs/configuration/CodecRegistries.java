package org.bson.codecs.configuration;

public class CodecRegistries {

    public static CodecRegistry fromRegistries(CodecRegistry a, CodecRegistry b) {
        return new CodecRegistry();
    }

    public static CodecRegistry fromProviders(CodecProvider p) {
        return new CodecRegistry();
    }
}
