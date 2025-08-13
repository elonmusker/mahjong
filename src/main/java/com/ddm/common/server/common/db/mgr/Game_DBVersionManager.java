package com.ddm.common.server.common.db.mgr;

import com.ddm.common.server.common.db.DBCons;
import com.ddm.common.server.common.db.IDBConnectionFactory;
import com.ddm.common.server.common.db.version.DBVersionManager;

/**
 * The implementation class of DB version manager and automatic updates
 * 
 * @change Clark
 */
public class Game_DBVersionManager extends DBVersionManager {
    private static Game_DBVersionManager instance = null;

    public static Game_DBVersionManager getInstance() {
        if (null == instance)
            instance = new Game_DBVersionManager();

        return instance;
    }

    @Override
    public IDBConnectionFactory getConn() {
        return DBCons.getDBFactory();
    }
}
