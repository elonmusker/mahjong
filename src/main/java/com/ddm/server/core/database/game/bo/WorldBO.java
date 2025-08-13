package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class WorldBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "defaultFamilyID", comment = "默认工会ID")
    private long defaultFamilyID;
    @DataBaseField(type = "bigint(20)", fieldname = "firstStartTime", comment = "开服时间毫秒")
    private long firstStartTime;

    public WorldBO() {
        id = 0;
        defaultFamilyID = 0L;
        firstStartTime = 0L;
    }

    public WorldBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        defaultFamilyID = rs.getLong(2);
        firstStartTime = rs.getLong(3);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new WorldBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return 0;
    }

    @Override
    public String getItemsName() {
        return "`id`, `defaultFamilyID`, `firstStartTime`";
    }

    @Override
    public String getTableName() {
        return "`world`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(defaultFamilyID).append("', ");
        strBuf.append("'").append(firstStartTime).append("', ");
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

    // 默认工会ID
    public long getDefaultFamilyID() { return this.defaultFamilyID; }
    public void setDefaultFamilyID(long defaultFamilyID) {
        if(defaultFamilyID==this.defaultFamilyID) 
            return;
        this.defaultFamilyID = defaultFamilyID; 
    }
    public void saveDefaultFamilyID(long defaultFamilyID) {
        if(defaultFamilyID==this.defaultFamilyID) 
            return;
        this.defaultFamilyID = defaultFamilyID;
        saveField("defaultFamilyID", defaultFamilyID);
    }

    // 开服时间毫秒
    public long getFirstStartTime() { return this.firstStartTime; }
    public void setFirstStartTime(long firstStartTime) {
        if(firstStartTime==this.firstStartTime) 
            return;
        this.firstStartTime = firstStartTime; 
    }
    public void saveFirstStartTime(long firstStartTime) {
        if(firstStartTime==this.firstStartTime) 
            return;
        this.firstStartTime = firstStartTime;
        saveField("firstStartTime", firstStartTime);
    }



    @Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `defaultFamilyID` = '").append(defaultFamilyID).append("',");
        sBuilder.append(" `firstStartTime` = '").append(firstStartTime).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `world` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`defaultFamilyID` bigint(20) NOT NULL DEFAULT '0' COMMENT '默认工会ID',"
                + "`firstStartTime` bigint(20) NOT NULL DEFAULT '0' COMMENT '开服时间毫秒',"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='全服数据'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
