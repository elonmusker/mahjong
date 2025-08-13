package com.ddm.common.server.common.db.mgr;


import com.ddm.common.server.common.db.DBCons;
import com.ddm.common.server.common.db.IDBConnectionFactory;
import com.ddm.common.server.common.db.version.DBVersionManager;

/**
 * The implementation class of DB version manager and automatic updates
 * 
 * @change Clark
 */
public class Zle_DBVersionManager extends DBVersionManager {
    private static Zle_DBVersionManager instance = null;

    public static Zle_DBVersionManager getInstance() {
        if (null == instance)
            instance = new Zle_DBVersionManager();

        return instance;
    }

    @Override
    public IDBConnectionFactory getConn() {
        return DBCons.getZleDBFactory();
    }
}
