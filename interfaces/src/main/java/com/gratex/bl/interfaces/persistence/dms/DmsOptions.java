// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence.dms;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Options controlling the download of documents from the DMS.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DmsOptions {

    /** whether to set the {@code Content-Disposition} header on the response */
    private boolean dispositionHeader;

    /** whether to restrict access to the current user's files */
    private boolean onlyCurrentUser;
}
