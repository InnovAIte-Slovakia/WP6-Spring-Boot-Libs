// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.service;

import com.gratex.rqlAntlr.model.ITraverse;
import lombok.Getter;
import lombok.Setter;

import java.io.OutputStream;
import java.util.List;

/**
 * Options for find (list) operations.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Getter
@Setter
public class FindOptions extends GetOptions {

    /** RQL fields allowed in the query, restricting the combination of fields that may be matched. */
    private List rqlMatchFields;

    /** When {@code true}, no hard limit is applied to the result size (e.g. for data export). */
    private boolean noLimit;

    /** Pre-parsed RQL traverse, bypassing runtime parsing of the query string. */
    private ITraverse traversable;

    /** Output stream used to serialize results (e.g. for export to CSV). */
    private OutputStream outputStream;

    public FindOptions() {
        setMeta(false);
    }
}
