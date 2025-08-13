package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PlayerIconBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "*所属玩家ID")
    private long pid;
    @DataBaseField(type = "int(11)", fieldname = "refCard", comment = "卡牌ID")
    private int refCard;
    @DataBaseField(type = "int(11)", fieldname = "type", comment = "2-英雄头像,3-觉醒头像")
    private int type;

    public PlayerIconBO() {
        id = 0;
        pid = 0L;
        refCard = 0;
        type = 0;
    }

    public PlayerIconBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        pid = rs.getLong(2);
        refCard = rs.getInt(3);
        type = rs.getInt(4);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new PlayerIconBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return getPid();
    }

    @Override
    public String getItemsName() {
        return "`id`, `pid`, `refCard`, `type`";
    }

    @Override
    public String getTableName() {
        return "`playerIcon`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(refCard).append("', ");
        strBuf.append("'").append(type).append("', ");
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

    // 卡牌ID
    public int getRefCard() { return this.refCard; }
    public void setRefCard(int refCard) {
        if(refCard==this.refCard) 
            return;
        this.refCard = refCard; 
    }
    public void saveRefCard(int refCard) {
        if(refCard==this.refCard) 
            return;
        this.refCard = refCard;
        saveField("refCard", refCard);
    }

    // 2-英雄头像,3-觉醒头像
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



    @Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `pid` = '").append(pid).append("',");
        sBuilder.append(" `refCard` = '").append(refCard).append("',");
        sBuilder.append(" `type` = '").append(type).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `playerIcon` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '*所属玩家ID',"
                + "`refCard` int(11) NOT NULL DEFAULT '0' COMMENT '卡牌ID',"
                + "`type` int(11) NOT NULL DEFAULT '0' COMMENT '2-英雄头像,3-觉醒头像',"
                + "KEY `pid` (`pid`),"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='玩家头像表,按表的id字段排序'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
