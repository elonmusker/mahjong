package com.ddm.common.server.common.db.version;

import com.ddm.common.server.common.db.IBaseBO;
import com.ddm.common.server.common.db.IDBConnectionFactory;

import java.sql.ResultSet;
import java.util.List;

public class DBVersionInfoBO implements IBaseBO {

    private long m_id;
    private String m_version;
    private String m_info;

    public DBVersionInfoBO() {
        this.m_id = 0;
        this.m_version = "0.0.0";
        this.m_info = "";
    }

    public DBVersionInfoBO(DBVersionInfoBO _bo) {
        this.m_id = _bo.m_id;
        this.m_version = _bo.m_version;
        this.m_info = _bo.m_info;
    }

    public DBVersionInfoBO(int id, String version, String info) {
        this.m_id = id;
        this.m_version = version;
        this.m_info = info;
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Override
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        DBVersionInfoBO bo = new DBVersionInfoBO();

        bo.m_id = rs.getInt(1);
        bo.m_version = rs.getString(2);
        bo.m_info = rs.getString(3);

        list.add(bo);
    }

    public String createTableSql() {
        return String.format("CREATE TABLE %s (%s int(11) NOT NULL, %s varchar(64) NOT NULL, %s varchar(64), PRIMARY KEY (%s));", this.getTableName(), "ID",
                "Version", "Info", "ID");
    }

    @Override
    public String getItemsName() {
        return "`ID`, `Version`, `Info`";
    }

    @Override
    public String getTableName() {
        return "`TableVersionInfo`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();

        strBuf.append(m_id).append(",'");
        strBuf.append(m_version).append("','");
        strBuf.append(m_info).append("'");

        return strBuf.toString();
    }

    @Override
    public void setId(long iID) {
        m_id = iID;
    }

    @Override
    public long getId() {
        return m_id;
    }

    public void setVersion(String version) {
        m_version = version;
    }

    public String getVersion() {
        return m_version;
    }

    public void setInfo(String info) {
        m_info = info;
    }

    public String getInfo() {
        return m_info;
    }

    @Override
    public IDBConnectionFactory getConnectionFactory() {
        return null;
    }
}
