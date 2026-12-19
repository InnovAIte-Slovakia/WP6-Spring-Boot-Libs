// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.rql.mongo;

import com.gratex.bl.database.PathInfo;
import lombok.Getter;
import lombok.Setter;
import org.bson.conversions.Bson;

import java.util.List;

/**
 * Result of resolving an RQL {@code $lookup}: the target collection and id
 * field used to join, plus optional pre-resolved ids and remote path info.
 */
@Getter
@Setter
public class LookupOut {

    /** collection to look up in */
    private String collectionName;
    /** field in the target collection used as join key */
    private String entityIdField;
    /** ids resolved ahead of the aggregation, when available */
    private List<String> entityIds;
    /** optional {@code $switch} expression used to remap the joined values (e.g. for lookup sort) */
    private Bson switchExpression;
    /** model/path info of the looked-up (remote) entity */
    private PathInfo pathInfo;

    /** @return {@code true} when no lookup target was resolved */
    public boolean isEmpty() {
        return entityIds == null && collectionName == null && entityIdField == null;
    }
}
