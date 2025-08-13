package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class RechargeOrderBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "玩家角色id")
    private long pid;
    @DataBaseField(type = "bigint(20)", fieldname = "accountID", comment = "账号ID")
    private long accountID;
    @DataBaseField(type = "varchar(500)", fieldname = "productid", comment = "商品id")
    private String productid;
    @DataBaseField(type = "int(11)", fieldname = "quantity", comment = "商品id")
    private int quantity;
    @DataBaseField(type = "int(11)", fieldname = "orderTime", comment = "到游戏服务器上时间")
    private int orderTime;
    @DataBaseField(type = "int(11)", fieldname = "deliverTime", comment = "到游戏服务器上时间")
    private int deliverTime;
    @DataBaseField(type = "varchar(100)", fieldname = "cporderid", comment = "cp定单号,php正式的，唯一")
    private String cporderid;
    @DataBaseField(type = "varchar(500)", fieldname = "adfromOrderid", comment = "渠道支付定单号")
    private String adfromOrderid;
    @DataBaseField(type = "varchar(500)", fieldname = "serverID", comment = "服务器ID")
    private String serverID;
    @DataBaseField(type = "varchar(500)", fieldname = "carrier", comment = "运营商")
    private String carrier;
    @DataBaseField(type = "varchar(500)", fieldname = "platform", comment = "平台ios，andriod，越狱")
    private String platform;
    @DataBaseField(type = "varchar(500)", fieldname = "adfrom", comment = "pp，360，qq 主来源1")
    private String adfrom;
    @DataBaseField(type = "varchar(500)", fieldname = "adfrom2", comment = "二级来源")
    private String adfrom2;
    @DataBaseField(type = "varchar(500)", fieldname = "gameid", comment = "梦加内部游戏id")
    private String gameid;
    @DataBaseField(type = "varchar(500)", fieldname = "appID", comment = "appID")
    private String appID;
    @DataBaseField(type = "varchar(500)", fieldname = "status", comment = "订单状态-已付款，已领取，已取消")
    private String status;

    public RechargeOrderBO() {
        id = 0;
        pid = 0L;
        accountID = 0L;
        productid = "";
        quantity = 0;
        orderTime = 0;
        deliverTime = 0;
        cporderid = "";
        adfromOrderid = "";
        serverID = "";
        carrier = "";
        platform = "";
        adfrom = "";
        adfrom2 = "";
        gameid = "";
        appID = "";
        status = "";
    }

    public RechargeOrderBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        pid = rs.getLong(2);
        accountID = rs.getLong(3);
        productid = rs.getString(4);
        quantity = rs.getInt(5);
        orderTime = rs.getInt(6);
        deliverTime = rs.getInt(7);
        cporderid = rs.getString(8);
        adfromOrderid = rs.getString(9);
        serverID = rs.getString(10);
        carrier = rs.getString(11);
        platform = rs.getString(12);
        adfrom = rs.getString(13);
        adfrom2 = rs.getString(14);
        gameid = rs.getString(15);
        appID = rs.getString(16);
        status = rs.getString(17);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new RechargeOrderBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return 0;
    }

    @Override
    public String getItemsName() {
        return "`id`, `pid`, `accountID`, `productid`, `quantity`, `orderTime`, `deliverTime`, `cporderid`, `adfromOrderid`, `serverID`, `carrier`, `platform`, `adfrom`, `adfrom2`, `gameid`, `appID`, `status`";
    }

    @Override
    public String getTableName() {
        return "`rechargeOrder`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(accountID).append("', ");
        strBuf.append("'").append(productid == null ? null : productid.replace("'","''")).append("', ");
        strBuf.append("'").append(quantity).append("', ");
        strBuf.append("'").append(orderTime).append("', ");
        strBuf.append("'").append(deliverTime).append("', ");
        strBuf.append("'").append(cporderid == null ? null : cporderid.replace("'","''")).append("', ");
        strBuf.append("'").append(adfromOrderid == null ? null : adfromOrderid.replace("'","''")).append("', ");
        strBuf.append("'").append(serverID == null ? null : serverID.replace("'","''")).append("', ");
        strBuf.append("'").append(carrier == null ? null : carrier.replace("'","''")).append("', ");
        strBuf.append("'").append(platform == null ? null : platform.replace("'","''")).append("', ");
        strBuf.append("'").append(adfrom == null ? null : adfrom.replace("'","''")).append("', ");
        strBuf.append("'").append(adfrom2 == null ? null : adfrom2.replace("'","''")).append("', ");
        strBuf.append("'").append(gameid == null ? null : gameid.replace("'","''")).append("', ");
        strBuf.append("'").append(appID == null ? null : appID.replace("'","''")).append("', ");
        strBuf.append("'").append(status == null ? null : status.replace("'","''")).append("', ");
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

    // 账号ID
    public long getAccountID() { return this.accountID; }
    public void setAccountID(long accountID) {
        if(accountID==this.accountID) 
            return;
        this.accountID = accountID; 
    }
    public void saveAccountID(long accountID) {
        if(accountID==this.accountID) 
            return;
        this.accountID = accountID;
        saveField("accountID", accountID);
    }

    // 商品id
    public String getProductid() { return this.productid; }
    public void setProductid(String productid) {
        if(productid.equals(this.productid)) 
            return;
        this.productid = productid; 
    }
    public void saveProductid(String productid) {
        if(productid.equals(this.productid)) 
            return;
        this.productid = productid;
        saveField("productid", productid);
    }

    // 商品id
    public int getQuantity() { return this.quantity; }
    public void setQuantity(int quantity) {
        if(quantity==this.quantity) 
            return;
        this.quantity = quantity; 
    }
    public void saveQuantity(int quantity) {
        if(quantity==this.quantity) 
            return;
        this.quantity = quantity;
        saveField("quantity", quantity);
    }

    // 到游戏服务器上时间
    public int getOrderTime() { return this.orderTime; }
    public void setOrderTime(int orderTime) {
        if(orderTime==this.orderTime) 
            return;
        this.orderTime = orderTime; 
    }
    public void saveOrderTime(int orderTime) {
        if(orderTime==this.orderTime) 
            return;
        this.orderTime = orderTime;
        saveField("orderTime", orderTime);
    }

    // 到游戏服务器上时间
    public int getDeliverTime() { return this.deliverTime; }
    public void setDeliverTime(int deliverTime) {
        if(deliverTime==this.deliverTime) 
            return;
        this.deliverTime = deliverTime; 
    }
    public void saveDeliverTime(int deliverTime) {
        if(deliverTime==this.deliverTime) 
            return;
        this.deliverTime = deliverTime;
        saveField("deliverTime", deliverTime);
    }

    // cp定单号,php正式的，唯一
    public String getCporderid() { return this.cporderid; }
    public void setCporderid(String cporderid) {
        if(cporderid.equals(this.cporderid)) 
            return;
        this.cporderid = cporderid; 
    }
    public void saveCporderid(String cporderid) {
        if(cporderid.equals(this.cporderid)) 
            return;
        this.cporderid = cporderid;
        saveField("cporderid", cporderid);
    }

    // 渠道支付定单号
    public String getAdfromOrderid() { return this.adfromOrderid; }
    public void setAdfromOrderid(String adfromOrderid) {
        if(adfromOrderid.equals(this.adfromOrderid)) 
            return;
        this.adfromOrderid = adfromOrderid; 
    }
    public void saveAdfromOrderid(String adfromOrderid) {
        if(adfromOrderid.equals(this.adfromOrderid)) 
            return;
        this.adfromOrderid = adfromOrderid;
        saveField("adfromOrderid", adfromOrderid);
    }

    // 服务器ID
    public String getServerID() { return this.serverID; }
    public void setServerID(String serverID) {
        if(serverID.equals(this.serverID)) 
            return;
        this.serverID = serverID; 
    }
    public void saveServerID(String serverID) {
        if(serverID.equals(this.serverID)) 
            return;
        this.serverID = serverID;
        saveField("serverID", serverID);
    }

    // 运营商
    public String getCarrier() { return this.carrier; }
    public void setCarrier(String carrier) {
        if(carrier.equals(this.carrier)) 
            return;
        this.carrier = carrier; 
    }
    public void saveCarrier(String carrier) {
        if(carrier.equals(this.carrier)) 
            return;
        this.carrier = carrier;
        saveField("carrier", carrier);
    }

    // 平台ios，andriod，越狱
    public String getPlatform() { return this.platform; }
    public void setPlatform(String platform) {
        if(platform.equals(this.platform)) 
            return;
        this.platform = platform; 
    }
    public void savePlatform(String platform) {
        if(platform.equals(this.platform)) 
            return;
        this.platform = platform;
        saveField("platform", platform);
    }

    // pp，360，qq 主来源1
    public String getAdfrom() { return this.adfrom; }
    public void setAdfrom(String adfrom) {
        if(adfrom.equals(this.adfrom)) 
            return;
        this.adfrom = adfrom; 
    }
    public void saveAdfrom(String adfrom) {
        if(adfrom.equals(this.adfrom)) 
            return;
        this.adfrom = adfrom;
        saveField("adfrom", adfrom);
    }

    // 二级来源
    public String getAdfrom2() { return this.adfrom2; }
    public void setAdfrom2(String adfrom2) {
        if(adfrom2.equals(this.adfrom2)) 
            return;
        this.adfrom2 = adfrom2; 
    }
    public void saveAdfrom2(String adfrom2) {
        if(adfrom2.equals(this.adfrom2)) 
            return;
        this.adfrom2 = adfrom2;
        saveField("adfrom2", adfrom2);
    }

    // 梦加内部游戏id
    public String getGameid() { return this.gameid; }
    public void setGameid(String gameid) {
        if(gameid.equals(this.gameid)) 
            return;
        this.gameid = gameid; 
    }
    public void saveGameid(String gameid) {
        if(gameid.equals(this.gameid)) 
            return;
        this.gameid = gameid;
        saveField("gameid", gameid);
    }

    // appID
    public String getAppID() { return this.appID; }
    public void setAppID(String appID) {
        if(appID.equals(this.appID)) 
            return;
        this.appID = appID; 
    }
    public void saveAppID(String appID) {
        if(appID.equals(this.appID)) 
            return;
        this.appID = appID;
        saveField("appID", appID);
    }

    // 订单状态-已付款，已领取，已取消
    public String getStatus() { return this.status; }
    public void setStatus(String status) {
        if(status.equals(this.status)) 
            return;
        this.status = status; 
    }
    public void saveStatus(String status) {
        if(status.equals(this.status)) 
            return;
        this.status = status;
        saveField("status", status);
    }



    @Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `pid` = '").append(pid).append("',");
        sBuilder.append(" `accountID` = '").append(accountID).append("',");
        sBuilder.append(" `productid` = '").append(productid == null ? null : productid.replace("'","''")).append("',");
        sBuilder.append(" `quantity` = '").append(quantity).append("',");
        sBuilder.append(" `orderTime` = '").append(orderTime).append("',");
        sBuilder.append(" `deliverTime` = '").append(deliverTime).append("',");
        sBuilder.append(" `cporderid` = '").append(cporderid == null ? null : cporderid.replace("'","''")).append("',");
        sBuilder.append(" `adfromOrderid` = '").append(adfromOrderid == null ? null : adfromOrderid.replace("'","''")).append("',");
        sBuilder.append(" `serverID` = '").append(serverID == null ? null : serverID.replace("'","''")).append("',");
        sBuilder.append(" `carrier` = '").append(carrier == null ? null : carrier.replace("'","''")).append("',");
        sBuilder.append(" `platform` = '").append(platform == null ? null : platform.replace("'","''")).append("',");
        sBuilder.append(" `adfrom` = '").append(adfrom == null ? null : adfrom.replace("'","''")).append("',");
        sBuilder.append(" `adfrom2` = '").append(adfrom2 == null ? null : adfrom2.replace("'","''")).append("',");
        sBuilder.append(" `gameid` = '").append(gameid == null ? null : gameid.replace("'","''")).append("',");
        sBuilder.append(" `appID` = '").append(appID == null ? null : appID.replace("'","''")).append("',");
        sBuilder.append(" `status` = '").append(status == null ? null : status.replace("'","''")).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `rechargeOrder` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '玩家角色id',"
                + "`accountID` bigint(20) NOT NULL DEFAULT '0' COMMENT '账号ID',"
                + "`productid` varchar(500) NOT NULL DEFAULT '' COMMENT '商品id',"
                + "`quantity` int(11) NOT NULL DEFAULT '0' COMMENT '商品id',"
                + "`orderTime` int(11) NOT NULL DEFAULT '0' COMMENT '到游戏服务器上时间',"
                + "`deliverTime` int(11) NOT NULL DEFAULT '0' COMMENT '到游戏服务器上时间',"
                + "`cporderid` varchar(100) NOT NULL DEFAULT '' COMMENT 'cp定单号,php正式的，唯一',"
                + "`adfromOrderid` varchar(500) NOT NULL DEFAULT '' COMMENT '渠道支付定单号',"
                + "`serverID` varchar(500) NOT NULL DEFAULT '' COMMENT '服务器ID',"
                + "`carrier` varchar(500) NOT NULL DEFAULT '' COMMENT '运营商',"
                + "`platform` varchar(500) NOT NULL DEFAULT '' COMMENT '平台ios，andriod，越狱',"
                + "`adfrom` varchar(500) NOT NULL DEFAULT '' COMMENT 'pp，360，qq 主来源1',"
                + "`adfrom2` varchar(500) NOT NULL DEFAULT '' COMMENT '二级来源',"
                + "`gameid` varchar(500) NOT NULL DEFAULT '' COMMENT '梦加内部游戏id',"
                + "`appID` varchar(500) NOT NULL DEFAULT '' COMMENT 'appID',"
                + "`status` varchar(500) NOT NULL DEFAULT '' COMMENT '订单状态-已付款，已领取，已取消',"
                + "KEY `cporderid` (`cporderid`),"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='玩家地宫记录'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
