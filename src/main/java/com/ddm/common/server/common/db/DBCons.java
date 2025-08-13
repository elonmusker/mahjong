package com.ddm.common.server.common.db;

public class DBCons {

    private static IDBConnectionFactory DBFactory = null;
    private static IDBConnectionFactory logDBFactory = null;
    private static IDBConnectionFactory zleDBFactory = null;

    public static IDBConnectionFactory getDBFactory() {
        return DBFactory;
    }

    public static void setDBFactory(IDBConnectionFactory aGameDBFactory) {
        DBFactory = aGameDBFactory;
    }

    public static IDBConnectionFactory getLogDBFactory() {
        return logDBFactory;
    }

    public static void setLogDBFactory(IDBConnectionFactory aLogDBFactory) {
        logDBFactory = aLogDBFactory;
    }
    
 
    public static IDBConnectionFactory getZleDBFactory() {
        return zleDBFactory;
    }

    public static void setZleDBFactory(IDBConnectionFactory aLogDBFactory) {
        zleDBFactory = aLogDBFactory;
    }
}
