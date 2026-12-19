// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence;

import org.bson.conversions.Bson;

import java.util.List;

/**
 * Repository that supports MongoDB aggregation queries.
 *
 * <p>Extends {@link EntityRepository} with a method to create an aggregation finder
 * from pipeline stages.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface EntityAggregateRepository extends EntityRepository {

    /**
     * Creates an aggregation query from the given stages.
     *
     * @param stages aggregation stages built using {@code Aggregates} helper
     * @return find query builder for the aggregation
     */
    EntityAggregateFinder aggregate(List<Bson> stages);
}
