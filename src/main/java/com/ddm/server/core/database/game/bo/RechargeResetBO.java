package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class RechargeResetBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "varchar(100)", fieldname = "goodsid", comment = "商品id")
    private String goodsid;
    @DataBaseField(type = "varchar(500)", fieldname = "resetSign", comment = "重置签名")
    private String resetSign;

    public RechargeResetBO() {
        id = 0;
        goodsid = "";
        resetSign = "";
    }

    public RechargeResetBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        goodsid = rs.getString(2);
        resetSign = rs.getString(3);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new RechargeResetBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return 0;
    }

    @Override
    public String getItemsName() {
        return "`id`, `goodsid`, `resetSign`";
    }

    @Override
    public String getTableName() {
        return "`rechargeReset`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(goodsid == null ? null : goodsid.replace("'","''")).append("', ");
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

    // 商品id
    public String getGoodsid() { return this.goodsid; }
    public void setGoodsid(String goodsid) {
        if(goodsid.equals(this.goodsid)) 
            return;
        this.goodsid = goodsid; 
    }
    public void saveGoodsid(String goodsid) {
        if(goodsid.equals(this.goodsid)) 
            return;
        this.goodsid = goodsid;
        saveField("goodsid", goodsid);
    }

    // 重置签名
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
        sBuilder.append(" `goodsid` = '").append(goodsid == null ? null : goodsid.replace("'","''")).append("',");
        sBuilder.append(" `resetSign` = '").append(resetSign == null ? null : resetSign.replace("'","''")).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `rechargeReset` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`goodsid` varchar(100) NOT NULL DEFAULT '' COMMENT '商品id',"
                + "`resetSign` varchar(500) NOT NULL DEFAULT '' COMMENT '重置签名',"
                + "KEY `goodsid` (`goodsid`),"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='玩家大富翁信息表'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
