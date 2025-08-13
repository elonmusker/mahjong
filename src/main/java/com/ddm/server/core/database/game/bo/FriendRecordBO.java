package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class FriendRecordBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "所属玩家ID")
    private long pid;
    @DataBaseField(type = "int(11)", fieldname = "lastGiveTime", comment = "最近赠送时间[秒]")
    private int lastGiveTime;
    @DataBaseField(type = "int(11)", fieldname = "lastRecvTime", comment = "最近领取时间[秒]")
    private int lastRecvTime;
    @DataBaseField(type = "int(11)", fieldname = "giveTimes", comment = "每日赠送礼包次数")
    private int giveTimes;
    @DataBaseField(type = "int(11)", fieldname = "gainFriendShip", comment = "每日获得友情义气值")
    private int gainFriendShip;
    @DataBaseField(type = "int(11)", fieldname = "recvStamina", comment = "每日可领取体力值")
    private int recvStamina;

    public FriendRecordBO() {
        id = 0;
        pid = 0L;
        lastGiveTime = 0;
        lastRecvTime = 0;
        giveTimes = 0;
        gainFriendShip = 0;
        recvStamina = 0;
    }

    public FriendRecordBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        pid = rs.getLong(2);
        lastGiveTime = rs.getInt(3);
        lastRecvTime = rs.getInt(4);
        giveTimes = rs.getInt(5);
        gainFriendShip = rs.getInt(6);
        recvStamina = rs.getInt(7);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new FriendRecordBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return getPid();
    }

    @Override
    public String getItemsName() {
        return "`id`, `pid`, `lastGiveTime`, `lastRecvTime`, `giveTimes`, `gainFriendShip`, `recvStamina`";
    }

    @Override
    public String getTableName() {
        return "`friendRecord`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(lastGiveTime).append("', ");
        strBuf.append("'").append(lastRecvTime).append("', ");
        strBuf.append("'").append(giveTimes).append("', ");
        strBuf.append("'").append(gainFriendShip).append("', ");
        strBuf.append("'").append(recvStamina).append("', ");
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

    // 所属玩家ID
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

    // 最近赠送时间[秒]
    public int getLastGiveTime() { return this.lastGiveTime; }
    public void setLastGiveTime(int lastGiveTime) {
        if(lastGiveTime==this.lastGiveTime) 
            return;
        this.lastGiveTime = lastGiveTime; 
    }
    public void saveLastGiveTime(int lastGiveTime) {
        if(lastGiveTime==this.lastGiveTime) 
            return;
        this.lastGiveTime = lastGiveTime;
        saveField("lastGiveTime", lastGiveTime);
    }

    // 最近领取时间[秒]
    public int getLastRecvTime() { return this.lastRecvTime; }
    public void setLastRecvTime(int lastRecvTime) {
        if(lastRecvTime==this.lastRecvTime) 
            return;
        this.lastRecvTime = lastRecvTime; 
    }
    public void saveLastRecvTime(int lastRecvTime) {
        if(lastRecvTime==this.lastRecvTime) 
            return;
        this.lastRecvTime = lastRecvTime;
        saveField("lastRecvTime", lastRecvTime);
    }

    // 每日赠送礼包次数
    public int getGiveTimes() { return this.giveTimes; }
    public void setGiveTimes(int giveTimes) {
        if(giveTimes==this.giveTimes) 
            return;
        this.giveTimes = giveTimes; 
    }
    public void saveGiveTimes(int giveTimes) {
        if(giveTimes==this.giveTimes) 
            return;
        this.giveTimes = giveTimes;
        saveField("giveTimes", giveTimes);
    }

    // 每日获得友情义气值
    public int getGainFriendShip() { return this.gainFriendShip; }
    public void setGainFriendShip(int gainFriendShip) {
        if(gainFriendShip==this.gainFriendShip) 
            return;
        this.gainFriendShip = gainFriendShip; 
    }
    public void saveGainFriendShip(int gainFriendShip) {
        if(gainFriendShip==this.gainFriendShip) 
            return;
        this.gainFriendShip = gainFriendShip;
        saveField("gainFriendShip", gainFriendShip);
    }

    // 每日可领取体力值
    public int getRecvStamina() { return this.recvStamina; }
    public void setRecvStamina(int recvStamina) {
        if(recvStamina==this.recvStamina) 
            return;
        this.recvStamina = recvStamina; 
    }
    public void saveRecvStamina(int recvStamina) {
        if(recvStamina==this.recvStamina) 
            return;
        this.recvStamina = recvStamina;
        saveField("recvStamina", recvStamina);
    }



    @Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `pid` = '").append(pid).append("',");
        sBuilder.append(" `lastGiveTime` = '").append(lastGiveTime).append("',");
        sBuilder.append(" `lastRecvTime` = '").append(lastRecvTime).append("',");
        sBuilder.append(" `giveTimes` = '").append(giveTimes).append("',");
        sBuilder.append(" `gainFriendShip` = '").append(gainFriendShip).append("',");
        sBuilder.append(" `recvStamina` = '").append(recvStamina).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `friendRecord` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '所属玩家ID',"
                + "`lastGiveTime` int(11) NOT NULL DEFAULT '0' COMMENT '最近赠送时间[秒]',"
                + "`lastRecvTime` int(11) NOT NULL DEFAULT '0' COMMENT '最近领取时间[秒]',"
                + "`giveTimes` int(11) NOT NULL DEFAULT '0' COMMENT '每日赠送礼包次数',"
                + "`gainFriendShip` int(11) NOT NULL DEFAULT '0' COMMENT '每日获得友情义气值',"
                + "`recvStamina` int(11) NOT NULL DEFAULT '0' COMMENT '每日可领取体力值',"
                + "UNIQUE INDEX `pid` (`pid`),"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='好友赠送礼包记录-每日刷新'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
