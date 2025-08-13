package com.ddm.common.server.common.db.version;


import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.db.IDBConnectionFactory;
import com.ddm.common.server.common.db.SQLExecutor;

/**
 * @author Aaron
 *
 */
public abstract class AbstractCreateDBTable implements ICreateDBTable {

    // the db name

    private String m_dbName = "";
    // the table version
    private String m_tableName = "";

    /**
     * construction
     *
     * @param dbName
     * @param tableName
     */
    protected AbstractCreateDBTable(String dbName, String tableName) {
        m_dbName = dbName;
        m_tableName = tableName;
    }

    /**
     * get db name
     *
     * @return
     */
    public String getDBName() {
        return m_dbName;
    }

    /**
     * get db table name
     *
     * @return
     */
    public String getTableName() {
        return m_tableName;
    }

    /**
     * get creating sql of the current db table
     *
     * @return
     */
    public abstract String getCreateSql();

    /*
     * (non-Javadoc)
     * 
     * @see BaseDB.DB.VersionManager.IUpdateDBVersion#run()
     */
    @Override
    public boolean run(IDBConnectionFactory _conInfo) {
        boolean isOk = false;

        try {
            // CommLogD.info("sql : " + sql);
            isOk = SQLExecutor.execute(this.getCreateSql(), _conInfo);
        } catch (Throwable e) {
            return false;
        } finally {
            if (isOk) {
                CommLogD.info("process db=[{}] table=[{}]: succeed!", m_dbName, m_tableName);
            } else {
                CommLogD.error("process db=[{}] table=[{}]: failed!", m_dbName, m_tableName);
            }
        }
        return isOk;
    }
}
