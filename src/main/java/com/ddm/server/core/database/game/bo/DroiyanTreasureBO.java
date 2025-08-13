package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class DroiyanTreasureBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "玩家id")
    private long pid;
    @DataBaseField(type = "int(11)", fieldname = "treasure_id", comment = "获得密保")
    private int treasure_id;
    @DataBaseField(type = "int(11)", fieldname = "gain_time", comment = "发生时间")
    private int gain_time;
    @DataBaseField(type = "int(11)", fieldname = "expire_time", comment = "过期时间")
    private int expire_time;

    public DroiyanTreasureBO() {
        id = 0;
        pid = 0L;
        treasure_id = 0;
        gain_time = 0;
        expire_time = 0;
    }

    public DroiyanTreasureBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        pid = rs.getLong(2);
        treasure_id = rs.getInt(3);
        gain_time = rs.getInt(4);
        expire_time = rs.getInt(5);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new DroiyanTreasureBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return getId();
    }

    @Override
    public String getItemsName() {
        return "`id`, `pid`, `treasure_id`, `gain_time`, `expire_time`";
    }

    @Override
    public String getTableName() {
        return "`droiyan_treasure`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(treasure_id).append("', ");
        strBuf.append("'").append(gain_time).append("', ");
        strBuf.append("'").append(expire_time).append("', ");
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

    // 玩家id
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

    // 获得密保
    public int getTreasureId() { return this.treasure_id; }
    public void setTreasureId(int treasure_id) {
        if(treasure_id==this.treasure_id) 
            return;
        this.treasure_id = treasure_id; 
    }
    public void saveTreasureId(int treasure_id) {
        if(treasure_id==this.treasure_id) 
            return;
        this.treasure_id = treasure_id;
        saveField("treasure_id", treasure_id);
    }

    // 发生时间
    public int getGainTime() { return this.gain_time; }
    public void setGainTime(int gain_time) {
        if(gain_time==this.gain_time) 
            return;
        this.gain_time = gain_time; 
    }
    public void saveGainTime(int gain_time) {
        if(gain_time==this.gain_time) 
            return;
        this.gain_time = gain_time;
        saveField("gain_time", gain_time);
    }

    // 过期时间
    public int getExpireTime() { return this.expire_time; }
    public void setExpireTime(int expire_time) {
        if(expire_time==this.expire_time) 
            return;
        this.expire_time = expire_time; 
    }
    public void saveExpireTime(int expire_time) {
        if(expire_time==this.expire_time) 
            return;
        this.expire_time = expire_time;
        saveField("expire_time", expire_time);
    }



    @Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `pid` = '").append(pid).append("',");
        sBuilder.append(" `treasure_id` = '").append(treasure_id).append("',");
        sBuilder.append(" `gain_time` = '").append(gain_time).append("',");
        sBuilder.append(" `expire_time` = '").append(expire_time).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `droiyan_treasure` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '玩家id',"
                + "`treasure_id` int(11) NOT NULL DEFAULT '0' COMMENT '获得密保',"
                + "`gain_time` int(11) NOT NULL DEFAULT '0' COMMENT '发生时间',"
                + "`expire_time` int(11) NOT NULL DEFAULT '0' COMMENT '过期时间',"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='决战记录'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
