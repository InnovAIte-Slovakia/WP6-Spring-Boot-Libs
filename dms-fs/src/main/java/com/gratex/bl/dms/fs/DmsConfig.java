// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.dms.fs;

import com.gratex.bl.dms.fs.thumbnail.ImageThumbnail;
import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.bl.interfaces.persistence.dms.DmsThumbnail;
import com.gratex.bl.interfaces.persistence.dms.FileStorageService;
import com.gratex.bl.interfaces.persistence.dms.FileStorageServiceTransaction;
import com.gratex.bl.interfaces.persistence.dms.FileTransactionListener;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;
import java.util.List;

/**
 * Spring configuration that registers the default file-system backed document storage stack: the
 * {@link FsDms} store, its {@link FsDmsTransaction} transaction bridge, the {@link FsDmsCleanUp} cron
 * job and the {@link ImageThumbnail} provider.
 *
 * <p>Every bean is declared with {@code @ConditionalOnMissingBean} so an application can replace any
 * single piece (for example with a database backed {@code FileStorageService}) without disabling the
 * rest of the defaults.</p>
 */
@Configuration
public class DmsConfig {

    /**
     * Creates the default {@link FileStorageService} backed by the local file system.
     *
     * @param root               root directory of the document store, bound from {@code dms.root}
     * @param thumbnails         thumbnail providers considered when writing documents
     * @param thumbnailSize      maximum thumbnail edge length in pixels, bound from {@code dms.thumbnail}
     * @param transactionContext provider of the current execution-scoped transaction context
     * @return a new {@link FsDms} instance
     */
    @Bean
    @ConditionalOnMissingBean(FileStorageService.class)
    public FileStorageService fileStorageService(@Value("${dms.root}") String root,
                                                 List<DmsThumbnail> thumbnails,
                                                 @Value("${dms.thumbnail:0}") int thumbnailSize,
                                                 ObjectProvider<TransactionContext> transactionContext) {
        return new FsDms(Path.of(root), thumbnails, thumbnailSize, transactionContext);
    }

    /**
     * Creates the default clean-up job for the document store.
     *
     * @param transaction transaction bridge used to enumerate and purge uncommitted documents
     * @return a new {@link FsDmsCleanUp} instance
     */
    @Bean
    @ConditionalOnMissingBean(DmsCleanUp.class)
    public DmsCleanUp dmsCleanUp(FileStorageServiceTransaction transaction) {
        return new FsDmsCleanUp(transaction);
    }

    /**
     * Creates the transaction bridge and registers it on the given store.
     *
     * @param s         the document store to manage
     * @param listeners additional listeners notified after commit and purge events
     * @return a new {@link FsDmsTransaction} bound to {@code s}
     */
    @Bean
    @ConditionalOnMissingBean(FileStorageServiceTransaction.class)
    public FileStorageServiceTransaction fileStorageServiceTransaction(FileStorageService s,
                                                                       List<FileTransactionListener> listeners) {
        return new FsDmsTransaction(s, listeners);
    }

    /**
     * Creates the default thumbnail provider based on the JDK image I/O stack.
     *
     * @param maxPixels maximum source image area in pixels, bound from
     *                  {@code dms.thumbnail.max-pixels}
     * @return a new {@link ImageThumbnail} instance
     */
    @Bean
    @ConditionalOnMissingBean(DmsThumbnail.class)
    public DmsThumbnail dmsThumbnail(@Value("${dms.thumbnail.max-pixels:9000000}") int maxPixels) {
        return new ImageThumbnail(maxPixels);
    }
}
