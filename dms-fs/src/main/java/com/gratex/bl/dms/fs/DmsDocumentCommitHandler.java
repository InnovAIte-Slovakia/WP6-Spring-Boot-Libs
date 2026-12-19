// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.dms.fs;

import com.gratex.bl.interfaces.EntityContext;
import com.gratex.bl.interfaces.events.RepositoryEventHandler;
import com.gratex.bl.interfaces.persistence.dms.FileStorageServiceTransaction;
import com.gratex.bl.object.MapExt;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;

/**
 * Repository event handler that commits document-store files referenced by a successful transaction.
 *
 * <p>Documents are written in an uncommitted state so the clean-up job can remove them when the
 * business transaction fails. Once the transaction succeeds, the event carries the ids to commit in its
 * {@code commitDmsIds} parameter and this handler commits each of them.</p>
 */
@Component
@RequiredArgsConstructor
public class DmsDocumentCommitHandler implements RepositoryEventHandler {

    /** Transaction bridge used to commit the referenced documents. */
    private final FileStorageServiceTransaction fsDmsTransaction;

    /**
     * Commits every document id listed in the event's {@code commitDmsIds} parameter.
     *
     * @param event repository event whose parameters contain the {@code commitDmsIds} collection
     * @param ctx   entity context of the event, unused by this handler
     */
    @Override
    public void eval(MapExt event, EntityContext ctx) {
        Map<?, ?> params = (Map<?, ?>) event.get("parameters");
        Collection<String> commitDmsIds = (Collection<String>) params.get("commitDmsIds");
        for (String fileId : commitDmsIds) {
            fsDmsTransaction.commit(fileId);
        }
    }

    /**
     * Indicates that the handler is not eager, so it runs in the regular event phase after the entity
     * changes have been persisted.
     *
     * @return always {@code false}
     */
    @Override
    public boolean isEager() {
        return false;
    }

    /**
     * Indicates that the handler does not require a defined ordering relative to other handlers.
     *
     * @return always {@code false}
     */
    @Override
    public boolean isOrdered() {
        return false;
    }
}
