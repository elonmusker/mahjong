package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PlayerroomBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "*所属玩家ID")
    private long pid;
    @DataBaseField(type = "int(11)", fieldname = "midLeave", comment = "中途离开")
    private int midLeave;

    public PlayerroomBO() {
        id = 0;
        pid = 0L;
        midLeave = 0;
    }

    public PlayerroomBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        pid = rs.getLong(2);

        midLeave = rs.getInt(3);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new PlayerroomBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return 0;
    }

    @Override
    public String getItemsName() {
        return "`id`, `pid`, `midLeave`";
    }

    @Override
    public String getTableName() {
        return "`playerroom`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(midLeave).append("', ");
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

    // 中途离开
    public int getMidLeave() { return this.midLeave; }
    public void setMidLeave(int midLeave) {
        if(midLeave==this.midLeave) 
            return;
        this.midLeave = midLeave; 
    }
    public void saveMidLeave(int midLeave) {
        if(midLeave==this.midLeave) 
            return;
        this.midLeave = midLeave;
        saveField("midLeave", midLeave);
    }



    @Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `pid` = '").append(pid).append("',");
        sBuilder.append(" `midLeave` = '").append(midLeave).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `playerroom` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '*所属玩家ID',"
                + "`midLeave` int(11) NOT NULL DEFAULT '0' COMMENT '中途离开',"
//                + "KEY `pid` (`pid`),"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='红中麻将信息'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
