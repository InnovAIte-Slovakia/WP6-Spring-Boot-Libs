package com.gratex.bl.database;

import java.util.ArrayList;
import java.util.List;

public class TransactionSupportContext {

    private static final List<TransactionSupport> transactionSupportList = new ArrayList<>(0);

    public static void registerTransactionSupport(TransactionSupport s){
        synchronized (transactionSupportList){
            for (TransactionSupport x : transactionSupportList){
                if(x.getClass().equals(s.getClass())){
                    return;
                }
            }
            transactionSupportList.add(s);
        }
    }

    public static void destroy() {
        synchronized (transactionSupportList) {
            for (TransactionSupport s : transactionSupportList) s.releaseContext();
        }
    }

}
