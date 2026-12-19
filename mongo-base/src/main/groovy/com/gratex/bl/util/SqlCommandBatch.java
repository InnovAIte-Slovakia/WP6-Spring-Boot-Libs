package com.gratex.bl.util;

public interface SqlCommandBatch {

    SqlCommandBatch name(String name) ;

    SqlCommandBatch stopOnFirstError(boolean enable) ;

    SqlCommandBatch retryOnDeadlock(boolean enable);

    int execute();

    String getCmdForLog(String cmd);

    SqlCommandBatch add(String cmd);

    String getScript() ;

    SqlCommandBatch parse(String cmds);

    Exception getLastException();


}
