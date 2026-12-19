package org.bson.codecs.configuration;

import org.bson.codecs.Codec;

public interface CodecProvider {

    <T> Codec<T> get(final Class<T> clazz, final CodecRegistry registry);

}
