// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence;

import org.bson.codecs.configuration.CodecRegistry;
import org.bson.conversions.Bson;

import java.util.List;

/**
 * Finder that additionally supports MongoDB aggregation pipelines.
 *
 * <p>Extends {@link EntityFinder} with methods to set aggregation stages, control disk use
 * and configure the codec registry for result deserialization.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface EntityAggregateFinder extends EntityFinder {

    /**
     * Sets the aggregation pipeline stages.
     *
     * @param stages aggregation stages built using {@code Aggregates} helper
     * @return this finder
     */
    EntityAggregateFinder aggregate(List<Bson> stages);

    /**
     * @return the aggregation stages currently set, or {@code null}
     */
    List<Bson> getStages();

    /**
     * Enables or disables disk use for the aggregation.
     *
     * @param enable {@code true} to allow the aggregation to spill to disk
     * @return this finder
     */
    EntityAggregateFinder allowDiskUse(boolean enable);

    /**
     * @return the codec registry used to decode aggregation results
     */
    CodecRegistry getCodecRegistry();
}
