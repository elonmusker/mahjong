package com.ddm.common.server.common.db;


import com.ddm.common.server.common.CommLogD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class SQLExecutor {

    private static final byte[] emptyBinary = new byte[0];

    /**
     * 插入BO对象函数
     * 
     * @param con_pool
     * @param bo
     * @return
     */
    public static boolean InsertBO(IDBConnectionFactory con_pool, IBaseBO bo) {
        return InsertBO(con_pool, bo, null);
    }

    public static boolean InsertBO(IDBConnectionFactory con_pool, IBaseBO bo, ArrayList<byte[]> _binaryList) {
        Connection conn = null;
        PreparedStatement stmt = null;
        String SQL = null;
        long id = 0;
        int dealCount = 0;

        try {
            conn = con_pool.getConnection();
            SQL = "insert into " + bo.getTableName() + "(" + bo.getItemsName() + ") values (" + bo.getItemsValue() + ");";

            stmt = conn.prepareStatement(SQL, Statement.RETURN_GENERATED_KEYS);

            if (null != _binaryList) {
                for (int i = 0; i < _binaryList.size(); i++) {
                    byte[] binaryData = _binaryList.get(i);
                    if (null == binaryData) {
                        binaryData = emptyBinary;
                    }
                    stmt.setBytes(i + 1, binaryData);
                }
            }

            dealCount = stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    id = rs.getLong(1);
                }
            }
        } catch (SQLException ex) {
            CommLogD.error("SQLExecutor.insertBO('{}') error:{}", SQL, ex.getMessage(), ex);
        } finally {
            SQLUtil.close(null, stmt, conn);
        }

        if (id > 0) {
            bo.setId(id);
        }

        return dealCount > 0;
    }

    public static int ReplaceBO(IDBConnectionFactory con_pool, IBaseBO bo) {
        Connection conn = null;
        Statement stmt = null;
        String SQL = null;
        int resultCount = 0;

        try {
            conn = con_pool.getConnection();
            stmt = conn.createStatement();

            SQL = GetReplaceSql(bo);

            resultCount = stmt.executeUpdate(SQL);
        } catch (SQLException ex) {
            CommLogD.error("SQLExecutor.ReplaceBO('{}') error:{}", SQL, ex.getMessage());
            return -1;
        } finally {
            SQLUtil.close(null, stmt, conn);
        }

        return resultCount;
    }

    /**
     * 获取条件下FIRSTLINE到ENDLINE的数据列表 当endline为-1时为到底
     *
     * @param <T>
     * @param con_pool
     * @param condition
     * @param vo
     * @return
     * @throws IllegalAccessException
     * @throws InstantiationException
     */
    public static <T extends IBaseBO> List<T> getListByCondition(IDBConnectionFactory con_pool, Conditions condition, T vo) {

        List<T> res = new ArrayList<>();
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        String SQL = null;

        try {
            conn = con_pool.getConnection();
            stmt = conn.createStatement();

            condition.setTablesName(vo.getTableName());
            condition.setItemsName(vo.getItemsName());
            SQL = condition.getSQL();

            rs = stmt.executeQuery(SQL);
            while (rs.next()) {
                vo.getFromResultSet(rs, res);
            }
        } catch (Throwable ex) {
            CommLogD.error("SQLExecutor.getListByCondition('{}') error:{}", SQL, ex.getMessage());
            return res;
        } finally {
            SQLUtil.close(rs, stmt, conn);
        }

        return res;
    }

    /**
     * 根据Condition进行UPDATE
     *
     * @param con_pool
     * @param condition
     * @param updateString
     * @return
     */
    public static int updateByCondition(IDBConnectionFactory con_pool, Conditions condition, String updateString) {
        return updateByCondition(con_pool, condition, updateString, null);
    }

    public static int updateByCondition(IDBConnectionFactory con_pool, Conditions condition, String updateString, ArrayList<byte[]> _binaryList) {
        Connection conn = null;
        PreparedStatement stmt = null;
        String SQL = null;

        int resultCount = 0;

        try {
            conn = con_pool.getConnection();

            SQL = GetUpdateSql(condition, updateString);
            String conditionString = condition.getCondition();
            if (conditionString.trim().length() > 0) {
                SQL += " where " + conditionString;
            }
            SQL += ";";

            stmt = conn.prepareStatement(SQL);

            if (null != _binaryList) {
                for (int i = 0; i < _binaryList.size(); i++) {
                    byte[] binaryData = _binaryList.get(i);
                    if (null == binaryData) {
                        binaryData = emptyBinary;
                    }

                    stmt.setBytes(i + 1, binaryData);
                }
            }

            resultCount = stmt.executeUpdate();
        } catch (SQLException ex) {
            CommLogD.error("SQLExecutor.updateByCondition('{}') error:{}", SQL, ex.getMessage(), ex);
            return -1;
        } finally {
            SQLUtil.close(null, stmt, conn);
        }

        return resultCount;
    }

    /**
     * 根据Condition进行delete
     *
     * @param con_pool
     * @param condition
     * @return
     */
    public static int delByCondition(IDBConnectionFactory con_pool, Conditions condition) {
        Connection conn = null;
        Statement stmt = null;
        String SQL = null;

        int resultCount = 0;

        try {
            conn = con_pool.getConnection();
            stmt = conn.createStatement();

            SQL = "delete " + condition.getConditionAndTables() + ";";

            resultCount = stmt.executeUpdate(SQL);
        } catch (SQLException ex) {
            CommLogD.error("SQLExecutor.delByCondition('{}') error:{}", SQL, ex.getMessage(), ex);
            return -1;
        } finally {
            SQLUtil.close(null, stmt, conn);
        }

        return resultCount;
    }

    public static String GetUpdateSql(Conditions condition, String updateString) {
        return "update " + condition.getTablesName() + " set " + updateString;
    }

    public static <T extends IBaseBO> String GetInsertSql(List<T> bos) {
        if (bos.size() == 0)
            return "";

        StringBuilder sBuilder = new StringBuilder();
        IBaseBO bo = bos.get(0);
        sBuilder.append(String.format("insert into %s (%s) values (%s)", bo.getTableName(), bo.getItemsName(), bo.getItemsValue()));

        // 第二个开始
        for (int index = 1; index < bos.size(); index++)
            sBuilder.append(String.format(", (%s)", bos.get(index).getItemsValue()));

        sBuilder.append(";");
        return sBuilder.toString();
    }

    public static String GetReplaceSql(IBaseBO bo) {
        return "replace into " + bo.getTableName() + "(" + bo.getItemsName() + ") values (" + bo.getItemsValue() + ");";
    }

    static void LogSQLError(Throwable e, String sql) {
        CommLogD.error("SQLExecutor-SQL Error: [ '{}' ] {}", sql, e.getMessage());
    }

    public static boolean execute(String sql, IDBConnectionFactory con_pool) {
        Connection conn = null;
        Statement stmt = null;
        try {
            conn = con_pool.getConnection();
            stmt = conn.createStatement();
            stmt.execute(sql);
        } catch (SQLException e) {
            LogSQLError(e, sql);
            return false;
        } finally {
            SQLUtil.close(null, stmt, conn);
        }
        return true;
    }

    /**
     * ********************* do some sql operation<br>
     * and return the count of the data have been operate<br>
     *
     * @param sql
     * @param con_pool
     * @return
     */
    public static int executeUpdate(String sql, IDBConnectionFactory con_pool) {
        int dealCount = 0;
        Connection conn = null;
        Statement stmt = null;
        try {
            conn = con_pool.getConnection();
            stmt = conn.createStatement();
            dealCount = stmt.executeUpdate(sql);
        } catch (SQLException e) {
            LogSQLError(e, sql);
            return -1;
        } finally {
            SQLUtil.close(null, stmt, conn);
        }
        return dealCount;
    }

    public static int executeInsert(String sql, IDBConnectionFactory con_pool) {
        int lastID = 0;

        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = con_pool.getConnection();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    lastID = rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            LogSQLError(e, sql);
            return -1;
        } finally {
            SQLUtil.close(null, stmt, conn);
        }

        return lastID;
    }

    /**
     * 获取ID列表集合
     *
     * @param sql
     * @param con_pool
     * @return
     */
    public static List<Integer> getIDList(String sql, IDBConnectionFactory con_pool) {
        List<Integer> lstID = new ArrayList<>();

        Connection conn = null;
        Statement stmt = null;

        try {
            conn = con_pool.getConnection();
            stmt = conn.createStatement();
            try (ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    lstID.add(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            LogSQLError(e, sql);
            return null;
        } finally {
            SQLUtil.close(null, stmt, conn);
        }

        return lstID;
    }

    public static <T extends IBaseBO> List<T> executeQuery(String sql, IDBConnectionFactory con_pool, T bo) {
        List<T> listResult = new ArrayList<>();

        Statement stmt = null;
        ResultSet rs = null;
        Connection conn = null;

        try {
            conn = con_pool.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                bo.getFromResultSet(rs, listResult);
            }
        } catch (Throwable e) {
            LogSQLError(e, sql);
            return null;
        } finally {
            SQLUtil.close(rs, stmt, conn);
        }

        return listResult;
    }

    public static int executeQueryCount(String sql, IDBConnectionFactory con_pool) {
        Statement stmt = null;
        ResultSet rs = null;
        Connection conn = null;

        int nRet = 0;
        try {
            conn = con_pool.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);

            if (null != rs && rs.next()) {
                nRet = rs.getInt(1);
            }
        } catch (SQLException e) {
            LogSQLError(e, sql);
        } finally {
            SQLUtil.close(rs, stmt, conn);
        }

        return nRet;
    }

    public static void setUTF8(IDBConnectionFactory con_pool) {
        String sql = "SET NAMES 'utf8';";
        Connection conn = null;
        Statement stmt = null;
        try {
            conn = con_pool.getConnection();
            stmt = conn.createStatement();
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            LogSQLError(e, sql);
        } finally {
            SQLUtil.close(null, stmt, conn);
        }
    }
}
