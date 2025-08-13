package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PlayerRechargeInfoBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "玩家角色id")
    private long pid;
    @DataBaseField(type = "int(11)", fieldname = "monthCardRemains", comment = "月卡剩余天数")
    private int monthCardRemains;
    @DataBaseField(type = "int(11)", fieldname = "permantCardRemains", comment = "年卡剩余天数")
    private int permantCardRemains;

    public PlayerRechargeInfoBO() {
        id = 0;
        pid = 0L;
        monthCardRemains = 0;
        permantCardRemains = 0;
    }

    public PlayerRechargeInfoBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        pid = rs.getLong(2);
        monthCardRemains = rs.getInt(3);
        permantCardRemains = rs.getInt(4);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new PlayerRechargeInfoBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return 0;
    }

    @Override
    public String getItemsName() {
        return "`id`, `pid`, `monthCardRemains`, `permantCardRemains`";
    }

    @Override
    public String getTableName() {
        return "`playerRechargeInfo`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(monthCardRemains).append("', ");
        strBuf.append("'").append(permantCardRemains).append("', ");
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

    // 玩家角色id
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

    // 月卡剩余天数
    public int getMonthCardRemains() { return this.monthCardRemains; }
    public void setMonthCardRemains(int monthCardRemains) {
        if(monthCardRemains==this.monthCardRemains) 
            return;
        this.monthCardRemains = monthCardRemains; 
    }
    public void saveMonthCardRemains(int monthCardRemains) {
        if(monthCardRemains==this.monthCardRemains) 
            return;
        this.monthCardRemains = monthCardRemains;
        saveField("monthCardRemains", monthCardRemains);
    }

    // 年卡剩余天数
    public int getPermantCardRemains() { return this.permantCardRemains; }
    public void setPermantCardRemains(int permantCardRemains) {
        if(permantCardRemains==this.permantCardRemains) 
            return;
        this.permantCardRemains = permantCardRemains; 
    }
    public void savePermantCardRemains(int permantCardRemains) {
        if(permantCardRemains==this.permantCardRemains) 
            return;
        this.permantCardRemains = permantCardRemains;
        saveField("permantCardRemains", permantCardRemains);
    }



    @Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `pid` = '").append(pid).append("',");
        sBuilder.append(" `monthCardRemains` = '").append(monthCardRemains).append("',");
        sBuilder.append(" `permantCardRemains` = '").append(permantCardRemains).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `playerRechargeInfo` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '玩家角色id',"
                + "`monthCardRemains` int(11) NOT NULL DEFAULT '0' COMMENT '月卡剩余天数',"
                + "`permantCardRemains` int(11) NOT NULL DEFAULT '0' COMMENT '年卡剩余天数',"
                + "KEY `pid` (`pid`),"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='充值信息汇总'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
