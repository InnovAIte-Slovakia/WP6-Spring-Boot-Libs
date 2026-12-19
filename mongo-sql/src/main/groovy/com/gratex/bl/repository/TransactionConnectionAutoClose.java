package com.gratex.bl.repository;

import com.gratex.bl.boot.utils.db.ConnectionAutoClose;
import com.gratex.bl.interfaces.TransactionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Component
public class TransactionConnectionAutoClose implements ConnectionAutoClose , ApplicationContextAware {
    private static final Logger logger = LoggerFactory.getLogger(TransactionConnectionAutoClose.class);

    final String nm = "transactionConnectionAutoClose";

    volatile ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    public static class ConnectAutoCloseable implements AutoCloseable{
        private final List<Connection> connections = new ArrayList<>();

        public ConnectAutoCloseable(Connection c) {
            connections.add(c);
        }

        public void add(Connection c){
            connections.removeIf( x -> {
                try {
                    return x.isClosed();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            });
            connections.add(c);
        }

        @Override
        public void close() throws Exception {
            connections.removeIf( x -> {
                try {
                    return x.isClosed();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            });
            for(Connection x : connections){
                logger.error("connection leak in: "+x);
                x.close();
            }
        }
    }

    @Override
    public void register(final Connection c) {
        ApplicationContext actx = applicationContext;
        if(actx != null){
            TransactionContext tc = actx.getBean(TransactionContext.class);
            ConnectAutoCloseable ac = (ConnectAutoCloseable)tc.getCloseable(nm);
            if(ac == null){
                tc.putCloseable(nm, new ConnectAutoCloseable(c) );
            }else{
                ac.add(c);
            }
        }
    }
}
