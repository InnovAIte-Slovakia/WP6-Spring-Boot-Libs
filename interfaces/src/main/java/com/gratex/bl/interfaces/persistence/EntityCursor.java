// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence;

import com.gratex.bl.object.MapExt;

import java.io.Closeable;
import java.util.Iterator;

/**
 * Cursor for the iterative reading of entity records.
 *
 * <p>It is an {@link Iterator} over entity maps backed by a database cursor and a
 * {@link Closeable}; implementations should be closed after use to release database resources.</p>
 */
public interface EntityCursor extends Iterator<MapExt>, Closeable {
}
