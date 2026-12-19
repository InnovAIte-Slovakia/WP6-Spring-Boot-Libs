package com.gratex.bl.database;

import com.gratex.bl.boot.utils.db.AfterDbUpdate;
import com.gratex.bl.boot.utils.db.DatabaseEnvironment;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ContextBean implements InitializingBean {

    private volatile static AfterDbUpdate dbUpdate;

    public static AfterDbUpdate getDbUpdate() {
        return dbUpdate;
    }

    @Autowired(required = false)
    AfterDbUpdate afterDbUpdate;

    private volatile static DatabaseEnvironment env;

    public static DatabaseEnvironment getEnv() {
        return env;
    }

    @Autowired(required = false)
    DatabaseEnvironment databaseEnvironment;

    @Override
    public void afterPropertiesSet() throws Exception {
        dbUpdate = afterDbUpdate;
        env = databaseEnvironment;
    }
}
