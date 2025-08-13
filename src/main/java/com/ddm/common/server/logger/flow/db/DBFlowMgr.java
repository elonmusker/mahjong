package com.ddm.common.server.logger.flow.db;

import BaseCommon.CommClass;
import BaseTask.SyncTask.SyncTaskManager;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.db.SQLExecutor;
import com.ddm.common.server.common.db.SQLUtil;
import com.ddm.common.server.common.db.annotation.DataBaseField;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.*;
import java.util.Map.Entry;

public class DBFlowMgr {
    private static DBFlowMgr instance;

    private DBFlowMgr() {
    }

    public static DBFlowMgr getInstance() {
        if (instance == null) {
            instance = new DBFlowMgr();
        }
        return instance;
    }

    private Map<String, List<DBFlowBase>> logFlows = new HashMap<String, List<DBFlowBase>>();

    public void add(DBFlowBase DBLoggerBase) {
        List<DBFlowBase> list = logFlows.get(DBLoggerBase.getTableName());
        if (list == null) {
            list = new ArrayList<DBFlowBase>();
            logFlows.put(DBLoggerBase.getTableName(), list);
        }
        synchronized (list) {
            list.add(DBLoggerBase);
        }
    }

    private Connection getConnection() {
        return com.ddm.common.server.common.db.DBCons.getLogDBFactory().getConnection();
    }

    public void logAll() {
        Connection conn = null;

        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            java.sql.PreparedStatement pstmt = null;
            List<List<DBFlowBase>> loggers = new ArrayList<>(logFlows.values());
            for (List<DBFlowBase> list : loggers) {
                if (list.size() <= 0) {
                    continue;
                }
                try {
                    DBFlowBase template = list.get(0);
                    String insetSql = template.getInsertSql();
                    pstmt = conn.prepareStatement(insetSql);
                    synchronized (list) {
                        pstmt.getMaxRows();
                        for (DBFlowBase flow : list) {
                            flow.addToBatch(pstmt);
                            pstmt.addBatch();
                        }
                        list.clear();
                    }
                    pstmt.executeBatch();
                    conn.commit();

                } catch (Exception e) {
                    CommLogD.error("[DBFlowLoggerMgr]batch save [{}] log error message:{}", "", e.getMessage(), e);
                } finally {
                    SQLUtil.close(pstmt);
                }
            }
            conn.close();
        } catch (Exception e) {
            CommLogD.error("[DBFlowLoggerMgr]batch save log error message:{}", e.getMessage(), e);
        } finally {
            SQLUtil.close(conn);
        }

    }

    @SuppressWarnings("unchecked")
    public void updateDB(String packagePath) {

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            CommLogD.warn("==========开始检测[日志库]版本==============");

            // 读取当前所有的表
            List<String> tables = new ArrayList<String>();
            ResultSet rs = stmt.executeQuery("show TABLES;");
            while (rs.next()) {
                tables.add(rs.getString(1).toLowerCase());
            }

            List<Class<DBFlowBase>> tableToAdd = new ArrayList<>();
            List<String> fieldsToAdd = new ArrayList<String>();
            List<String> fieldsToUpdate = new ArrayList<String>();

            List<Class<?>> clazz = CommClass.getAllClassByInterface(DBFlowBase.class, packagePath);

            for (Class<?> cs : clazz) {
                DBFlowBase bo = (DBFlowBase) CommClass.forName(cs.getName()).newInstance();
                String tableName = bo.getTableName().replace("`", "");
                if (!tables.contains(tableName.toLowerCase())) {
                    tableToAdd.add((Class<DBFlowBase>) bo.getClass());
                    continue;
                }
                String sql = "desc " + bo.getTableName() + ";";
                rs = stmt.executeQuery(sql);
                // <field, type> - 数据库中的字段
                Map<String, String> fieldsInDB = new HashMap<String, String>();
                while (rs.next()) {
                    String field = rs.getString(1);
                    String type = rs.getString(2);
                    fieldsInDB.put(field, type);
                }
                // <field, type> - 代码中的字段
                Map<String, DataBaseField> fieldsInCode = new HashMap<>();
                for (Field curField : cs.getDeclaredFields()) {
                    DataBaseField dbinfo = curField.getAnnotation(DataBaseField.class);
                    if (dbinfo == null) {
                        continue;
                    }
                    if (dbinfo.size() == 0) { // 非列表类型
                        fieldsInCode.put(curField.getName(), dbinfo);
                    } else {// 列表类型
                        for (int i = 0; i < dbinfo.size(); ++i) {
                            fieldsInCode.put(curField.getName() + "_" + i, dbinfo);
                        }
                    }
                }
                // 记录需要升级的字段
                for (Entry<String, DataBaseField> fieldInCode : fieldsInCode.entrySet()) {
                    String fieldName = fieldInCode.getKey();
                    DataBaseField fieldInfo = fieldInCode.getValue();
                    if (!fieldsInDB.containsKey(fieldName)) {
                        fieldsToAdd.add(String.format("ALTER TABLE `%s` ADD `%s` %s;", tableName, fieldName, getFieldInfo(fieldInfo)));
                    } else if (checkFieldToUpdate(fieldInfo.type(), fieldsInDB.get(fieldName))) {
                        fieldsToUpdate.add(String.format("ALTER TABLE `%s` MODIFY COLUMN `%s`  %s ;", tableName, fieldName, getFieldInfo(fieldInfo)));
                    }
                }
            }
            // 添加数据库表
            for (Class<DBFlowBase> table : tableToAdd) {
                String tableName = table.getSimpleName().replace("Flow", "");
                CommLogD.info("添加新增数据库表 ：{}", tableName);
                String createSql = (String) table.getMethod("getCreateTableSQL").invoke(null);
                if (!SQLExecutor.execute(createSql, com.ddm.common.server.common.db.DBCons.getLogDBFactory())) {
                    CommLogD.error(tableName + " Create Fail!");
                }
            }
            // 添加字段
            if (!fieldsToAdd.isEmpty()) {
                for (String fieldSql : fieldsToAdd) {
                    CommLogD.info("添加字段, SQL：" + fieldSql);
                    conn.createStatement().execute(fieldSql);
                }
            }
            // 升级字段
            if (!fieldsToUpdate.isEmpty()) {
                for (String fieldSql : fieldsToUpdate) {
                    CommLogD.info("升级字段, SQL：" + fieldSql);
                    conn.createStatement().execute(fieldSql);
                }
            }
        } catch (Exception e) {
            CommLogD.error("升级数据库失败，原因" + e.getMessage(), e);
            System.exit(-1);
        }
        CommLogD.warn("==========数据库版本检测完毕==============");
    }

    private String getFieldInfo(DataBaseField dbinfo) {
        Object defaultValue = "";
        String type = dbinfo.type();
        if (type.startsWith("bytes") || type.startsWith("blob") || type.startsWith("text")) {
            return String.format("%s NOT NULL COMMENT '%s'", type, dbinfo.comment());
        } else if (type.startsWith("timestamp")) {
            return String.format("%s NULL DEFAULT NULL COMMENT '%s'", type, dbinfo.comment());
        } else if (type.startsWith("int") || type.startsWith("tinyint") || type.startsWith("bigint")) {
            defaultValue = 0;
        } else if (type.startsWith("varchar")) {
            defaultValue = "";
        } else {
            defaultValue = "";
        }
        return String.format("%s NOT NULL DEFAULT '%s' COMMENT '%s'", type, defaultValue, dbinfo.comment());
    }

    private boolean checkFieldToUpdate(String fieldInCode, String fieldInDB) {
        if (fieldInCode.equals(fieldInDB)) {
            return false;
        }

        // 检测Int类型
        List<String> intfields = Arrays.asList("tinyint(1)", "tinyint(2)", "tinyint(4)", "smallint(6)", "mediumint(9)", "int(11)", "bigint(20)");
        int idxIntCode = intfields.indexOf(fieldInCode);
        int idxIntDB = intfields.indexOf(fieldInDB);
        if (idxIntCode >= 0 && idxIntDB >= 0) {
            return idxIntCode > idxIntDB;
        }

        // 检测文本类型
        String sCodeTxtType = fieldInCode.startsWith("varchar") ? "varchar" : fieldInCode;
        String sDBTxtType = fieldInDB.startsWith("varchar") ? "varchar" : fieldInDB;
        // 检测varchar
        if (sDBTxtType.equals("varchar") && sCodeTxtType.equals("varchar")) {
            return Integer.valueOf(fieldInCode.split("\\W", 3)[1]) > Integer.valueOf(fieldInDB.split("\\W", 3)[1]);
        }
        List<String> textFields = Arrays.asList("varchar", "text", "mediumtext", "longtext");
        int idxTxtCode = textFields.indexOf(sCodeTxtType);
        int idxTxtDB = textFields.indexOf(sDBTxtType);
        if (idxTxtCode >= 0 && idxTxtDB >= 0) {
            return idxTxtCode > idxTxtDB;
        }
        return false;
    }

    public void start() {
        SyncTaskManager.schedule(200, () -> {
            logAll();
            return true;
        });
    }
}
