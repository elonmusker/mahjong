package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PlayerRechargeRecordBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "玩家角色id")
    private long pid;
    @DataBaseField(type = "varchar(500)", fieldname = "goodsID", comment = "商品id")
    private String goodsID;
    @DataBaseField(type = "int(11)", fieldname = "lastBuyTime", comment = "最近一次购买时间")
    private int lastBuyTime;
    @DataBaseField(type = "int(11)", fieldname = "buyCount", comment = "购买次数")
    private int buyCount;
    @DataBaseField(type = "varchar(500)", fieldname = "resetSign", comment = "重置标识")
    private String resetSign;

    public PlayerRechargeRecordBO() {
        id = 0;
        pid = 0L;
        goodsID = "";
        lastBuyTime = 0;
        buyCount = 0;
        resetSign = "";
    }

    public PlayerRechargeRecordBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        pid = rs.getLong(2);
        goodsID = rs.getString(3);
        lastBuyTime = rs.getInt(4);
        buyCount = rs.getInt(5);
        resetSign = rs.getString(6);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new PlayerRechargeRecordBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return 0;
    }

    @Override
    public String getItemsName() {
        return "`id`, `pid`, `goodsID`, `lastBuyTime`, `buyCount`, `resetSign`";
    }

    @Override
    public String getTableName() {
        return "`playerRechargeRecord`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(goodsID == null ? null : goodsID.replace("'","''")).append("', ");
        strBuf.append("'").append(lastBuyTime).append("', ");
        strBuf.append("'").append(buyCount).append("', ");
        strBuf.append("'").append(resetSign == null ? null : resetSign.replace("'","''")).append("', ");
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

    // 商品id
    public String getGoodsID() { return this.goodsID; }
    public void setGoodsID(String goodsID) {
        if(goodsID.equals(this.goodsID)) 
            return;
        this.goodsID = goodsID; 
    }
    public void saveGoodsID(String goodsID) {
        if(goodsID.equals(this.goodsID)) 
            return;
        this.goodsID = goodsID;
        saveField("goodsID", goodsID);
    }

    // 最近一次购买时间
    public int getLastBuyTime() { return this.lastBuyTime; }
    public void setLastBuyTime(int lastBuyTime) {
        if(lastBuyTime==this.lastBuyTime) 
            return;
        this.lastBuyTime = lastBuyTime; 
    }
    public void saveLastBuyTime(int lastBuyTime) {
        if(lastBuyTime==this.lastBuyTime) 
            return;
        this.lastBuyTime = lastBuyTime;
        saveField("lastBuyTime", lastBuyTime);
    }

    // 购买次数
    public int getBuyCount() { return this.buyCount; }
    public void setBuyCount(int buyCount) {
        if(buyCount==this.buyCount) 
            return;
        this.buyCount = buyCount; 
    }
    public void saveBuyCount(int buyCount) {
        if(buyCount==this.buyCount) 
            return;
        this.buyCount = buyCount;
        saveField("buyCount", buyCount);
    }

    // 重置标识
    public String getResetSign() { return this.resetSign; }
    public void setResetSign(String resetSign) {
        if(resetSign.equals(this.resetSign)) 
            return;
        this.resetSign = resetSign; 
    }
    public void saveResetSign(String resetSign) {
        if(resetSign.equals(this.resetSign)) 
            return;
        this.resetSign = resetSign;
        saveField("resetSign", resetSign);
    }



    @Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `pid` = '").append(pid).append("',");
        sBuilder.append(" `goodsID` = '").append(goodsID == null ? null : goodsID.replace("'","''")).append("',");
        sBuilder.append(" `lastBuyTime` = '").append(lastBuyTime).append("',");
        sBuilder.append(" `buyCount` = '").append(buyCount).append("',");
        sBuilder.append(" `resetSign` = '").append(resetSign == null ? null : resetSign.replace("'","''")).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `playerRechargeRecord` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '玩家角色id',"
                + "`goodsID` varchar(500) NOT NULL DEFAULT '' COMMENT '商品id',"
                + "`lastBuyTime` int(11) NOT NULL DEFAULT '0' COMMENT '最近一次购买时间',"
                + "`buyCount` int(11) NOT NULL DEFAULT '0' COMMENT '购买次数',"
                + "`resetSign` varchar(500) NOT NULL DEFAULT '' COMMENT '重置标识',"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='玩家地宫记录'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
