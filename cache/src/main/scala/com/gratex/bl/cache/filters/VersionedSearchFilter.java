package com.gratex.bl.cache.filters;

import com.gratex.bl.application.ApplicationEnvironment;
import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.bl.interfaces.cache.EnumCacheVersionedProvider;
import com.gratex.bl.interfaces.cache.EnumSearchMode;
import com.gratex.bl.utils.Pair;
import org.springframework.context.ApplicationContext;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.Temporal;
import java.util.EnumSet;
import java.util.function.Predicate;

public class VersionedSearchFilter<T>  extends SearchFilter<T> {

    final EnumCacheVersionedProvider<T> verProvider;
    final ApplicationContext ctx;

    public VersionedSearchFilter(EnumCacheVersionedProvider<T> verProvider, ApplicationContext context) {
        super(verProvider);
        this.ctx = context;
        this.verProvider = verProvider;

    }

    LocalDateTime getTransactionTime(){
        TransactionContext tx = ctx.getBean(TransactionContext.class);
        if(tx == null) throw new RuntimeException("context context not found");
        LocalDateTime t = tx.getTransactionTime();
        if(t == null) throw new RuntimeException("context time not found "+tx);
        return t;
    }

    private LocalDateTime normalizeDate ( LocalDate date){
        Instant milis = date.atStartOfDay(ApplicationEnvironment.getDefaultTimeZone()).toInstant();
        return LocalDateTime.ofInstant( milis, ZoneOffset.UTC);
    }

    @Override
    public Predicate<T> get() {
        LocalDateTime transactionTime = getTransactionTime();

        Predicate<T> cnd = t -> {
            Pair<Temporal, Temporal> p =  verProvider.versionInterval(t);
            // <start, end)
            Temporal startN = p.left();
            Temporal endN = p.right();

            if ( startN instanceof LocalDate)
                startN = normalizeDate((LocalDate) startN);

            if ( endN instanceof LocalDate)
                endN = normalizeDate(((LocalDate) endN).plusDays(1));

            LocalDateTime start = (LocalDateTime)startN;
            LocalDateTime end = (LocalDateTime)endN;

            if(start.isAfter(end))
                throw new RuntimeException("incorrect interval "+p);

            boolean isCurrent = (start.equals(transactionTime) || start.isBefore(transactionTime)) && end.isAfter(transactionTime);
            return isCurrent;
        };

        return super.get().and(cnd);
    }

    @Override
    public Predicate<T> get(EnumSet<EnumSearchMode> options) {
        LocalDateTime transactionTime = getTransactionTime();

        Predicate<T> cnd = t -> {
            Pair<Temporal, Temporal> p =  verProvider.versionInterval(t);
            // <start, end)
            Temporal startN = p.left();
            Temporal endN = p.right();

            if ( startN instanceof LocalDate)
                startN = normalizeDate((LocalDate) startN);

            if ( endN instanceof LocalDate)
                endN = normalizeDate(((LocalDate) endN).plusDays(1));

            LocalDateTime start = (LocalDateTime)startN;
            LocalDateTime end = (LocalDateTime)endN;

            if(start.isAfter(end))
                throw new RuntimeException("incorrect interval "+p);

            boolean isCurrent = (start.equals(transactionTime) || start.isBefore(transactionTime)) && end.isAfter(transactionTime);

            if(options.contains(EnumSearchMode.Current) || options.contains(EnumSearchMode.Past) || options.contains(EnumSearchMode.Future)){
                if(isCurrent && !options.contains(EnumSearchMode.Current))
                    return false;

                boolean isPast = end.isBefore(transactionTime) || end.equals(transactionTime);
                if(isPast && !options.contains(EnumSearchMode.Past))
                    return false;

                boolean isFuture = start.isAfter(transactionTime);
                return !isFuture || options.contains(EnumSearchMode.Future);

            }else{ // default Current
                return isCurrent;
            }
        };

        return super.get(options).and(cnd);

    }
}
