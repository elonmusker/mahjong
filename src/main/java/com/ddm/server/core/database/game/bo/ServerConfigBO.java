package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ServerConfigBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "varchar(500)", fieldname = "key", comment = "键")
    private String key;
    @DataBaseField(type = "varchar(500)", fieldname = "value", comment = "值")
    private String value;

    public ServerConfigBO() {
        id = 0;
        key = "";
        value = "";
    }

    public ServerConfigBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        key = rs.getString(2);
        value = rs.getString(3);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new ServerConfigBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return 0;
    }

    @Override
    public String getItemsName() {
        return "`id`, `key`, `value`";
    }

    @Override
    public String getTableName() {
        return "`serverConfig`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(key == null ? null : key.replace("'","''")).append("', ");
        strBuf.append("'").append(value == null ? null : value.replace("'","''")).append("', ");
        strBuf.deleteCharAt(strBuf.length() - 2);
        return strBuf.toString();
    }

    @Override
    public ArrayList<byte[]> getInsertValueBytes() {
        ArrayList<byte[]> ret = new ArrayList<>();
        return ret;
    }

    @Override
    public void setId(long iID) {
        id = iID;
    }

    @Override
    public long getId() {
        return id;
    }

    // 键
    public String getKey() { return this.key; }
    public void setKey(String key) {
        if(key.equals(this.key)) 
            return;
        this.key = key; 
    }
    public void saveKey(String key) {
        if(key.equals(this.key)) 
            return;
        this.key = key;
        saveField("key", key);
    }

    // 值
    public String getValue() { return this.value; }
    public void setValue(String value) {
        if(value.equals(this.value)) 
            return;
        this.value = value; 
    }
    public void saveValue(String value) {
        if(value.equals(this.value)) 
            return;
        this.value = value;
        saveField("value", value);
    }



    @Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `key` = '").append(key == null ? null : key.replace("'","''")).append("',");
        sBuilder.append(" `value` = '").append(value == null ? null : value.replace("'","''")).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `serverConfig` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`key` varchar(500) NOT NULL DEFAULT '' COMMENT '键',"
                + "`value` varchar(500) NOT NULL DEFAULT '' COMMENT '值',"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='服务器动态配置'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
