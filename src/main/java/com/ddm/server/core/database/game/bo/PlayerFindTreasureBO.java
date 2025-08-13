package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PlayerFindTreasureBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "玩家pid")
    private long pid;
    @DataBaseField(type = "int(11)", fieldname = "total", comment = "累计寻宝次数")
    private int total;

    public PlayerFindTreasureBO() {
        id = 0;
        pid = 0L;
        total = 0;
    }

    public PlayerFindTreasureBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        pid = rs.getLong(2);
        total = rs.getInt(3);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new PlayerFindTreasureBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return getPid();
    }

    @Override
    public String getItemsName() {
        return "`id`, `pid`, `total`";
    }

    @Override
    public String getTableName() {
        return "`playerFindTreasure`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(total).append("', ");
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

    // 玩家pid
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

    // 累计寻宝次数
    public int getTotal() { return this.total; }
    public void setTotal(int total) {
        if(total==this.total) 
            return;
        this.total = total; 
    }
    public void saveTotal(int total) {
        if(total==this.total) 
            return;
        this.total = total;
        saveField("total", total);
    }



    @Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `pid` = '").append(pid).append("',");
        sBuilder.append(" `total` = '").append(total).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `playerFindTreasure` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '玩家pid',"
                + "`total` int(11) NOT NULL DEFAULT '0' COMMENT '累计寻宝次数',"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='玩家寻宝信息'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
