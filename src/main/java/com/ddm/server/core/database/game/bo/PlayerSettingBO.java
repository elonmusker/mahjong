package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PlayerSettingBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "*所属玩家ID")
    private long pid;
    @DataBaseField(type = "int(11)", fieldname = "type", comment = "设置类型,对应枚举类型ProtoEnum.SettingType")
    private int type;
    @DataBaseField(type = "int(11)", fieldname = "value", comment = "设置对应值")
    private int value;
    @DataBaseField(type = "int(11)", fieldname = "lastChangeTime", comment = "最近一次修改时间,单位秒")
    private int lastChangeTime;

    public PlayerSettingBO() {
        id = 0;
        pid = 0L;
        type = 0;
        value = 0;
        lastChangeTime = 0;
    }

    public PlayerSettingBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        pid = rs.getLong(2);
        type = rs.getInt(3);
        value = rs.getInt(4);
        lastChangeTime = rs.getInt(5);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new PlayerSettingBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return 0;
    }

    @Override
    public String getItemsName() {
        return "`id`, `pid`, `type`, `value`, `lastChangeTime`";
    }

    @Override
    public String getTableName() {
        return "`playerSetting`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(type).append("', ");
        strBuf.append("'").append(value).append("', ");
        strBuf.append("'").append(lastChangeTime).append("', ");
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

    // *所属玩家ID
    public long getPid() { return this.pid; }
    public void setPid(long pid) {
        if(pid==this.pid) 
            return;
        this.pid = pid; 
    }
    public void savePid(long pid) {
        if(pid==this.pid) 
            return;
        this.pid = pid;
        saveField("pid", pid);
    }

    // 设置类型,对应枚举类型ProtoEnum.SettingType
    public int getType() { return this.type; }
    public void setType(int type) {
        if(type==this.type) 
            return;
        this.type = type; 
    }
    public void saveType(int type) {
        if(type==this.type) 
            return;
        this.type = type;
        saveField("type", type);
    }

    // 设置对应值
    public int getValue() { return this.value; }
    public void setValue(int value) {
        if(value==this.value) 
            return;
        this.value = value; 
    }
    public void saveValue(int value) {
        if(value==this.value) 
            return;
        this.value = value;
        saveField("value", value);
    }

    // 最近一次修改时间,单位秒
    public int getLastChangeTime() { return this.lastChangeTime; }
    public void setLastChangeTime(int lastChangeTime) {
        if(lastChangeTime==this.lastChangeTime) 
            return;
        this.lastChangeTime = lastChangeTime; 
    }
    public void saveLastChangeTime(int lastChangeTime) {
        if(lastChangeTime==this.lastChangeTime) 
            return;
        this.lastChangeTime = lastChangeTime;
        saveField("lastChangeTime", lastChangeTime);
    }



    @Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `pid` = '").append(pid).append("',");
        sBuilder.append(" `type` = '").append(type).append("',");
        sBuilder.append(" `value` = '").append(value).append("',");
        sBuilder.append(" `lastChangeTime` = '").append(lastChangeTime).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `playerSetting` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '*所属玩家ID',"
                + "`type` int(11) NOT NULL DEFAULT '0' COMMENT '设置类型,对应枚举类型ProtoEnum.SettingType',"
                + "`value` int(11) NOT NULL DEFAULT '0' COMMENT '设置对应值',"
                + "`lastChangeTime` int(11) NOT NULL DEFAULT '0' COMMENT '最近一次修改时间,单位秒',"
//                + "KEY `pid` (`pid`),"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='玩家设置表,按表的id字段排序'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
