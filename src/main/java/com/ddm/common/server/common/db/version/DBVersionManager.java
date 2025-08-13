package com.ddm.common.server.common.db.version;

import BaseCommon.CommClass;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.Conditions;
import com.ddm.common.server.common.db.IDBConnectionFactory;
import com.ddm.common.server.common.db.SQLExecutor;
import com.ddm.common.server.common.db.annotation.DataBaseField;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.*;
import java.util.Map.Entry;


/**
 * The implementation class of DB version manager and automatic updates
 *
 * @author Aaron
 *
 */
public abstract class DBVersionManager extends AbstractDBVersionManager {

    // true when be initialized
    private boolean m_bInitializeOk = false;
    // the newest db version
    private String m_newestVersion = "0.0.0";
    // the bo of version info's record
    private DBVersionInfoBO m_versionBO = new DBVersionInfoBO();

    /**
     * constructor
     *
     */
    public DBVersionManager() {

    }

    @Override
    protected boolean initCurrentVersion() {
        if (m_bInitializeOk) {
            return true;
        }

        if (getConn() == null) {
            this._onError("initialize: db connection info has not been assigned!!!");
            return false;
        }

        List<DBVersionInfoBO> resultList = null;
        String sql = String.format("select * from %s", m_versionBO.getTableName());
        try {
            resultList = SQLExecutor.executeQuery(sql, getConn(), m_versionBO);
        } catch (Throwable e) {
            // this.onError(e.getMessage());
            // return false;
        } finally {
            if (resultList != null && resultList.size() > 0) {
                m_versionBO = resultList.get(0);
            } else {
                try {
                    SQLExecutor.execute(m_versionBO.createTableSql(), getConn());
                } catch (Throwable e) {
                    this._onError("initialize: create table failed!!!");
                    return false;
                }

                if (SQLExecutor.InsertBO(getConn(), m_versionBO) == false) {
                    this._onError("initialize: insert bo failed!!!");
                }
            }
        }

        this._clearLastError();
        m_bInitializeOk = true;
        return true;
    }

    @Override
    protected void _onError(String errorInfo) {
        this._setLastError(errorInfo);
        CommLogD.error(errorInfo);
    }

    @Override
    protected void _onMsg(String msg) {
        CommLogD.info(msg);
    }

    @Override
    public String getCurVersion() {
        return m_versionBO.getVersion();
    }

    @Override
    protected boolean _setCurVersion(String version) {
        Conditions cnd = new Conditions();
        cnd.setTablesName(m_versionBO.getTableName());
        cnd.addAndEquals("ID", m_versionBO.getId());

        int count = SQLExecutor.updateByCondition(getConn(), cnd, "Version='" + version + "'");
        return 1 == count;
    }

    @Override
    public String getNewestVersion() {
        return m_newestVersion;
    }

    /**
     * 设置当前DB最新版本. 使用 0.0.0 格式 注意,必须在执行版本检查之前设置最新版本号
     * 
     * @param ver
     */
    public void setNewestVersion(String ver) {
        m_newestVersion = ver;
    }

    /**
     * 设定update类路径并执行自动更新
     * 
     * @param packagePath
     *            版本更新实现类所在包名称
     * @return 出错时返回false
     */
    public boolean runAutoVersionUpdate(String packagePath) {
        regAllUpdate(packagePath);
        return this.run();
    }

    /**
     * 将指定包里面的所有BO注册到数据库中
     * 
     * @param packagePath
     *            BO所在的包
     * @return 出错时返回false
     */
    @SuppressWarnings("unchecked")
    public boolean checkAndUpdateVersion(String packagePath) {

        try (Connection conn = getConn().getConnection(); Statement stmt = conn.createStatement()) {
            CommLogD.warn("==========开始检测数据库版本==============");

            // 读取当前所有的表
            List<String> tables = new ArrayList<String>();
            ResultSet rs = stmt.executeQuery("show TABLES;");
            while (rs.next()) {
                tables.add(rs.getString(1).toLowerCase());
            }

            List<Class<BaseBO>> tableToAdd = new ArrayList<>();
            List<String> fieldsToAdd = new ArrayList<String>();
            List<String> fieldsToUpdate = new ArrayList<String>();

            List<Class<?>> clazz = CommClass.getAllClassByInterface(BaseBO.class, packagePath);

            for (Class<?> cs : clazz) {
                BaseBO bo = (BaseBO) CommClass.forName(cs.getName()).newInstance();
                String tableName = bo.getTableName().replace("`", "");
                if (!tables.contains(tableName.toLowerCase())) {
                    tableToAdd.add((Class<BaseBO>) bo.getClass());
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
            for (Class<BaseBO> table : tableToAdd) {
                CommLogD.info("添加新增数据库表 ：{}", table.getSimpleName().replace("BO", ""));
                this.addTable(table);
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
            CommLogD.error("升级数据库失败，请确认数据库连接配置，原因" + e.getMessage(), e);
            System.exit(-1);
        }
        CommLogD.warn("==========数据库版本检测完毕==============");
        return true;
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

    /**
     * 仅用于强制创建表
     * 
     * @return
     */
    @Override
    public boolean _createDBTable() {
        // To change body of generated methods, choose Tools | Templates.
        return super._createDBTable();
    }

    protected void regAllCreate(String path) {
        List<Class<?>> dealers = CommClass.getAllClassByInterface(AbstractCreateDBTable.class, path);

        for (Class<?> cs : dealers) {
            AbstractCreateDBTable dealer = null;
            try {
                dealer = (AbstractCreateDBTable) CommClass.forName(cs.getName()).newInstance();
            } catch (InstantiationException | IllegalAccessException | ClassNotFoundException e) {

            }

            if (null == dealer) {
                continue;
            }

            regVersionCreate(dealer);
        }
    }

    protected void regAllUpdate(String path) {
        List<Class<?>> dealers = CommClass.getAllClassByInterface(IUpdateDBVersion.class, path);

        for (Class<?> cs : dealers) {
            IUpdateDBVersion dealer = null;
            try {
                dealer = (IUpdateDBVersion) CommClass.forName(cs.getName()).newInstance();
            } catch (InstantiationException | IllegalAccessException | ClassNotFoundException e) {
            }

            if (null == dealer) {
                continue;
            }

            regVersionUpdate(dealer);
        }
    }

    // =============== 通用的修改表结构接口 ===================
    public <T extends BaseBO> boolean addTable(Class<T> clz) {

        String tableName;
        String sql;

        try {
            T bo = clz.newInstance();
            tableName = (String) clz.getMethod("getTableName").invoke(bo);
            sql = (String) clz.getMethod("getSql_TableCreate").invoke(null);
        } catch (Throwable ex) {
            //
            return false;
        }

        IDBConnectionFactory conn = getConn();
        if (!SQLExecutor.execute(sql, conn)) {
            CommLogD.error(tableName + " Create Fail!");
            return false;
        }

        return true;
    }

    public boolean addIndex(String tableName, String index) {
        IDBConnectionFactory conn = getConn();

        // info: INT(11) NOT NULL DEFAULT '0' COMMENT '注释'
        String sql = String.format("ALTER TABLE `%s` ADD INDEX `%s` (`%s`) USING BTREE ", tableName, index, index);
        if (!SQLExecutor.execute(sql, conn)) {
            CommLogD.error("addIndex {}.{} Fail!{}sql:{}", tableName, index, System.lineSeparator(), sql);
            return false;
        }

        return true;
    }
}
