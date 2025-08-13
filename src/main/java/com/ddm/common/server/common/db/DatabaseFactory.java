/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.ddm.common.server.common.db;

import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommTime;
import com.jolbox.bonecp.BoneCPDataSource;

import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;


/**
 *
 */
public class DatabaseFactory implements IDBConnectionFactory {

    private BoneCPDataSource _source = null;

    private static final String db_driver = "com.mysql.jdbc.Driver";
    private String _url;

    private void setDataSourceParams() {
        int maxconnPerPartition = Integer.getInteger("boneCP.maxconnPerPartition", 20);
        int minconnPerPartition = Integer.getInteger("boneCP.minconnPerPartition", 10);
        _source.setMaxConnectionsPerPartition(maxconnPerPartition);
        _source.setMinConnectionsPerPartition(minconnPerPartition);
        _source.setIdleConnectionTestPeriodInMinutes(2);
        _source.setIdleMaxAgeInMinutes(6);
        _source.setAcquireIncrement(5);
        _source.setReleaseHelperThreads(3);
    }

    public DatabaseFactory(String url, String user, String password) {
        CommLogD.info("数据库连接地址：{}", url);
        _url = url;
        _source = new BoneCPDataSource();
        _source.setDriverClass(db_driver);
        _source.setJdbcUrl(url);
        _source.setUsername(user);
        _source.setPassword(password);
        setDataSourceParams();
    }

    @Override
    public String getCatalog() {
        Connection conn = null;
        try {
            conn = _source.getConnection();
            return conn.getCatalog();
        } catch (SQLException e) {
            CommLogD.error(e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException ex) {
                    CommLogD.error(ex.getMessage(), ex);
                }
            }
        }
        return null;
    }

    @Override
    public PrintWriter getLogWriter() throws SQLException {
        return _source.getLogWriter();
    }

    @Override
    public void setLogWriter(PrintWriter out) throws SQLException {
        _source.setLogWriter(out);
    }

    @Override
    public void shutdown() {
        try {
            _source.close();
            _source.setLogWriter(null);
        } catch (Throwable ex) {
            CommLogD.error(null, ex);
        }
    }

    @Override
    public Connection getConnection() {
        try {
            long ms = CommTime.nowMS();
            Connection conn = _source.getConnection();
            long usedMs = CommTime.nowMS() - ms;
            if (usedMs > 100) {
                CommLogD.warn("DatabaseFactory getConnection() used {} ms, url {}", usedMs, _url);
            }
            return conn;
        } catch (SQLException ex) {
            CommLogD.error(null, ex);
        }
        return null;
    }

    public int getUsedConnectCount() {
        return _source.getTotalLeased();
    }
}
