// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.dms.fs;

import com.gratex.bl.interfaces.cron.AbstractCronJob;
import com.gratex.bl.interfaces.persistence.dms.FileStorageServiceTransaction;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;

/**
 * Scheduled clean-up job for the file-system document store.
 *
 * <p>Once a day it asks the {@link FileStorageServiceTransaction} to purge documents that were written
 * but never committed. The job resumes from the watermark stored by the previous run, so a missed
 * execution does not skip any day.</p>
 */
@RequiredArgsConstructor
public class FsDmsCleanUp extends AbstractCronJob implements DmsCleanUp {

    /** Transaction bridge used to enumerate and purge uncommitted documents. */
    private final FileStorageServiceTransaction transaction;

    /**
     * Returns the stable identifier of the cron job.
     *
     * @return the cron id {@code fsDmsCleanUp}
     */
    @Override
    public String cronId() {
        return "fsDmsCleanUp";
    }

    /**
     * Returns the cron expression that schedules the job daily at 01:00.
     *
     * @return the cron expression {@code 0 0 1 * * ?}
     */
    @Override
    public String cron() {
        return "0 0 1 * * ?";
    }

    /**
     * Runs the clean-up from the persisted watermark up to two days before today.
     *
     * <p>Each processed day advances the watermark, which is persisted at the end of the run.</p>
     */
    @Override
    public void run() {
        LocalDate dt = transaction.getDate();

        LocalDate now = LocalDate.now().minusDays(2);
        LocalDate to = now.plusDays(1);

        if (dt == null) {
            transaction.cleanUp(null, to.atStartOfDay());
        } else {
            while (!dt.isAfter(now)) {
                transaction.cleanUp(dt, to.atStartOfDay());
                dt = dt.plusDays(1);
            }
        }

        transaction.setDate(to);
    }
}
