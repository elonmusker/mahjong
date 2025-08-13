package com.ddm.common.server.common.db.version;


import com.ddm.common.server.common.db.IDBConnectionFactory;

/**
 * @author Aaron
 *
 */
public interface ICreateDBTable {

    /**
     * do logic for creating db table
     *
     * @param _conInfo
     * @return true if creating successfully, else false
     */
    public boolean run(IDBConnectionFactory _conInfo);
}
