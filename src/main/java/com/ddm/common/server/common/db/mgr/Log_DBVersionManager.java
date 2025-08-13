package com.ddm.common.server.common.db.mgr;

//import com.ddm.common.server.common.db.DBCons;
//import com.ddm.common.server.common.db.IDBConnectionFactory;
//import com.ddm.common.server.common.db.version.DBVersionManager;

import com.ddm.common.server.common.db.DBCons;
import com.ddm.common.server.common.db.IDBConnectionFactory;
import com.ddm.common.server.common.db.version.DBVersionManager;

/**
 * The implementation class of DB version manager and automatic updates
 * 
 * @change Clark
 */
public class Log_DBVersionManager extends DBVersionManager {
    private static Log_DBVersionManager instance = null;

    public static Log_DBVersionManager getInstance() {
        if (null == instance)
            instance = new Log_DBVersionManager();

        return instance;
    }

    @Override
    public IDBConnectionFactory getConn() {
        return DBCons.getLogDBFactory();
    }
}
