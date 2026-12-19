package org.bson.codecs;

import org.bson.BsonReader;
import org.bson.BsonWriter;

public interface Codec<T> {

    void encode(final BsonWriter writer, final T value, final EncoderContext encoderContext);
    T decode(final BsonReader reader, final DecoderContext decoderContext);
    Class<T> getEncoderClass();

}
