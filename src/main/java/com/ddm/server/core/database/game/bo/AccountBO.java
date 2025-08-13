package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class AccountBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "varchar(50)", fieldname = "open_id", comment = "平台用户openid")
    private String open_id;
    @DataBaseField(type = "varchar(128)", fieldname = "username", comment = "账号名")
    private String username;
    @DataBaseField(type = "varchar(32)", fieldname = "ip", comment = "当前登录IP")
    private String ip;
    @DataBaseField(type = "varchar(50)", fieldname = "mac", comment = "当前登录Mac地址")
    private String mac;
    @DataBaseField(type = "int(11)", fieldname = "loginTime", comment = "当前登录时间")
    private int loginTime;
    @DataBaseField(type = "varchar(32)", fieldname = "lastIp", comment = "上次登录IP")
    private String lastIp;
    @DataBaseField(type = "varchar(50)", fieldname = "lastMac", comment = "上次登录Mac")
    private String lastMac;
    @DataBaseField(type = "int(11)", fieldname = "lastLoginTime", comment = "上次登录日期")
    private int lastLoginTime;
    @DataBaseField(type = "int(11)", fieldname = "banExpiredTime", comment = "封号过期时间")
    private int banExpiredTime;
    @DataBaseField(type = "int(11)", fieldname = "lastServerId", comment = "最后登录的服务器ID")
    private int lastServerId;
    @DataBaseField(type = "varchar(30)", fieldname = "lastClientVersion", comment = "最后登录的客户端版本")
    private String lastClientVersion;
    @DataBaseField(type = "varchar(50)", fieldname = "adFrom", comment = "玩家渠道")
    private String adFrom;
    @DataBaseField(type = "varchar(50)", fieldname = "adFrom2", comment = "玩家二级渠道")
    private String adFrom2;
    @DataBaseField(type = "varchar(32)", fieldname = "regIp", comment = "注册IP")
    private String regIp;
    @DataBaseField(type = "varchar(50)", fieldname = "regMac", comment = "注册Mac地址")
    private String regMac;
    @DataBaseField(type = "int(11)", fieldname = "regTime", comment = "注册时间")
    private int regTime;
    @DataBaseField(type = "bigint(20)", fieldname = "createTime", comment = "创建时间毫秒")
    private long createTime;
    @DataBaseField(type = "varchar(500)", fieldname = "adid", comment = "设备ID")
    private String adid;
    @DataBaseField(type = "varchar(50)", fieldname = "nation", comment = "国家")
    private String nation;

    public AccountBO() {
        id = 0;
        open_id = "";
        username = "";
        ip = "";
        mac = "";
        loginTime = 0;
        lastIp = "";
        lastMac = "";
        lastLoginTime = 0;
        banExpiredTime = 0;
        lastServerId = 0;
        lastClientVersion = "";
        adFrom = "";
        adFrom2 = "";
        regIp = "";
        regMac = "";
        regTime = 0;
        createTime = 0L;
        adid = "";
        nation = "";
    }

    public AccountBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        open_id = rs.getString(2);
        username = rs.getString(3);
        ip = rs.getString(4);
        mac = rs.getString(5);
        loginTime = rs.getInt(6);
        lastIp = rs.getString(7);
        lastMac = rs.getString(8);
        lastLoginTime = rs.getInt(9);
        banExpiredTime = rs.getInt(10);
        lastServerId = rs.getInt(11);
        lastClientVersion = rs.getString(12);
        adFrom = rs.getString(13);
        adFrom2 = rs.getString(14);
        regIp = rs.getString(15);
        regMac = rs.getString(16);
        regTime = rs.getInt(17);
        createTime = rs.getLong(18);
        adid = rs.getString(19);
        nation = rs.getString(20);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new AccountBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return 0;
    }

    @Override
    public String getItemsName() {
        return "`id`, `open_id`, `username`, `ip`, `mac`, `loginTime`, `lastIp`, `lastMac`, `lastLoginTime`, `banExpiredTime`, `lastServerId`, `lastClientVersion`, `adFrom`, `adFrom2`, `regIp`, `regMac`, `regTime`, `createTime`, `adid`, `nation`";
    }

    @Override
    public String getTableName() {
        return "`account`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(open_id == null ? null : open_id.replace("'","''")).append("', ");
        strBuf.append("'").append(username == null ? null : username.replace("'","''")).append("', ");
        strBuf.append("'").append(ip == null ? null : ip.replace("'","''")).append("', ");
        strBuf.append("'").append(mac == null ? null : mac.replace("'","''")).append("', ");
        strBuf.append("'").append(loginTime).append("', ");
        strBuf.append("'").append(lastIp == null ? null : lastIp.replace("'","''")).append("', ");
        strBuf.append("'").append(lastMac == null ? null : lastMac.replace("'","''")).append("', ");
        strBuf.append("'").append(lastLoginTime).append("', ");
        strBuf.append("'").append(banExpiredTime).append("', ");
        strBuf.append("'").append(lastServerId).append("', ");
        strBuf.append("'").append(lastClientVersion == null ? null : lastClientVersion.replace("'","''")).append("', ");
        strBuf.append("'").append(adFrom == null ? null : adFrom.replace("'","''")).append("', ");
        strBuf.append("'").append(adFrom2 == null ? null : adFrom2.replace("'","''")).append("', ");
        strBuf.append("'").append(regIp == null ? null : regIp.replace("'","''")).append("', ");
        strBuf.append("'").append(regMac == null ? null : regMac.replace("'","''")).append("', ");
        strBuf.append("'").append(regTime).append("', ");
        strBuf.append("'").append(createTime).append("', ");
        strBuf.append("'").append(adid == null ? null : adid.replace("'","''")).append("', ");
        strBuf.append("'").append(nation == null ? null : nation.replace("'","''")).append("', ");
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

    // 平台用户openid
    public String getOpenId() { return this.open_id; }
    public void setOpenId(String open_id) {
        if(open_id.equals(this.open_id)) 
            return;
        this.open_id = open_id; 
    }
    public void saveOpenId(String open_id) {
        if(open_id.equals(this.open_id)) 
            return;
        this.open_id = open_id;
        saveField("open_id", open_id);
    }

    // 账号名
    public String getUsername() { return this.username; }
    public void setUsername(String username) {
        if(username.equals(this.username)) 
            return;
        this.username = username; 
    }
    public void saveUsername(String username) {
        if(username.equals(this.username)) 
            return;
        this.username = username;
        saveField("username", username);
    }

    // 当前登录IP
    public String getIp() { return this.ip; }
    public void setIp(String ip) {
        if(ip.equals(this.ip)) 
            return;
        this.ip = ip; 
    }
    public void saveIp(String ip) {
        if(ip.equals(this.ip)) 
            return;
        this.ip = ip;
        saveField("ip", ip);
    }

    // 当前登录Mac地址
    public String getMac() { return this.mac; }
    public void setMac(String mac) {
        if(mac.equals(this.mac)) 
            return;
        this.mac = mac; 
    }
    public void saveMac(String mac) {
        if(mac.equals(this.mac)) 
            return;
        this.mac = mac;
        saveField("mac", mac);
    }

    // 当前登录时间
    public int getLoginTime() { return this.loginTime; }
    public void setLoginTime(int loginTime) {
        if(loginTime==this.loginTime) 
            return;
        this.loginTime = loginTime; 
    }
    public void saveLoginTime(int loginTime) {
        if(loginTime==this.loginTime) 
            return;
        this.loginTime = loginTime;
        saveField("loginTime", loginTime);
    }

    // 上次登录IP
    public String getLastIp() { return this.lastIp; }
    public void setLastIp(String lastIp) {
        if(lastIp.equals(this.lastIp)) 
            return;
        this.lastIp = lastIp; 
    }
    public void saveLastIp(String lastIp) {
        if(lastIp.equals(this.lastIp)) 
            return;
        this.lastIp = lastIp;
        saveField("lastIp", lastIp);
    }

    // 上次登录Mac
    public String getLastMac() { return this.lastMac; }
    public void setLastMac(String lastMac) {
        if(lastMac.equals(this.lastMac)) 
            return;
        this.lastMac = lastMac; 
    }
    public void saveLastMac(String lastMac) {
        if(lastMac.equals(this.lastMac)) 
            return;
        this.lastMac = lastMac;
        saveField("lastMac", lastMac);
    }

    // 上次登录日期
    public int getLastLoginTime() { return this.lastLoginTime; }
    public void setLastLoginTime(int lastLoginTime) {
        if(lastLoginTime==this.lastLoginTime) 
            return;
        this.lastLoginTime = lastLoginTime; 
    }
    public void saveLastLoginTime(int lastLoginTime) {
        if(lastLoginTime==this.lastLoginTime) 
            return;
        this.lastLoginTime = lastLoginTime;
        saveField("lastLoginTime", lastLoginTime);
    }

    // 封号过期时间
    public int getBanExpiredTime() { return this.banExpiredTime; }
    public void setBanExpiredTime(int banExpiredTime) {
        if(banExpiredTime==this.banExpiredTime) 
            return;
        this.banExpiredTime = banExpiredTime; 
    }
    public void saveBanExpiredTime(int banExpiredTime) {
        if(banExpiredTime==this.banExpiredTime) 
            return;
        this.banExpiredTime = banExpiredTime;
        saveField("banExpiredTime", banExpiredTime);
    }

    // 最后登录的服务器ID
    public int getLastServerId() { return this.lastServerId; }
    public void setLastServerId(int lastServerId) {
        if(lastServerId==this.lastServerId) 
            return;
        this.lastServerId = lastServerId; 
    }
    public void saveLastServerId(int lastServerId) {
        if(lastServerId==this.lastServerId) 
            return;
        this.lastServerId = lastServerId;
        saveField("lastServerId", lastServerId);
    }

    // 最后登录的客户端版本
    public String getLastClientVersion() { return this.lastClientVersion; }
    public void setLastClientVersion(String lastClientVersion) {
        if(lastClientVersion.equals(this.lastClientVersion)) 
            return;
        this.lastClientVersion = lastClientVersion; 
    }
    public void saveLastClientVersion(String lastClientVersion) {
        if(lastClientVersion.equals(this.lastClientVersion)) 
            return;
        this.lastClientVersion = lastClientVersion;
        saveField("lastClientVersion", lastClientVersion);
    }

    // 玩家渠道
    public String getAdFrom() { return this.adFrom; }
    public void setAdFrom(String adFrom) {
        if(adFrom.equals(this.adFrom)) 
            return;
        this.adFrom = adFrom; 
    }
    public void saveAdFrom(String adFrom) {
        if(adFrom.equals(this.adFrom)) 
            return;
        this.adFrom = adFrom;
        saveField("adFrom", adFrom);
    }

    // 玩家二级渠道
    public String getAdFrom2() { return this.adFrom2; }
    public void setAdFrom2(String adFrom2) {
        if(adFrom2.equals(this.adFrom2)) 
            return;
        this.adFrom2 = adFrom2; 
    }
    public void saveAdFrom2(String adFrom2) {
        if(adFrom2.equals(this.adFrom2)) 
            return;
        this.adFrom2 = adFrom2;
        saveField("adFrom2", adFrom2);
    }

    // 注册IP
    public String getRegIp() { return this.regIp; }
    public void setRegIp(String regIp) {
        if(regIp.equals(this.regIp)) 
            return;
        this.regIp = regIp; 
    }
    public void saveRegIp(String regIp) {
        if(regIp.equals(this.regIp)) 
            return;
        this.regIp = regIp;
        saveField("regIp", regIp);
    }

    // 注册Mac地址
    public String getRegMac() { return this.regMac; }
    public void setRegMac(String regMac) {
        if(regMac.equals(this.regMac)) 
            return;
        this.regMac = regMac; 
    }
    public void saveRegMac(String regMac) {
        if(regMac.equals(this.regMac)) 
            return;
        this.regMac = regMac;
        saveField("regMac", regMac);
    }

    // 注册时间
    public int getRegTime() { return this.regTime; }
    public void setRegTime(int regTime) {
        if(regTime==this.regTime) 
            return;
        this.regTime = regTime; 
    }
    public void saveRegTime(int regTime) {
        if(regTime==this.regTime) 
            return;
        this.regTime = regTime;
        saveField("regTime", regTime);
    }

    // 创建时间毫秒
    public long getCreateTime() { return this.createTime; }
    public void setCreateTime(long createTime) {
        if(createTime==this.createTime) 
            return;
        this.createTime = createTime; 
    }
    public void saveCreateTime(long createTime) {
        if(createTime==this.createTime) 
            return;
        this.createTime = createTime;
        saveField("createTime", createTime);
    }

    // 设备ID
    public String getAdid() { return this.adid; }
    public void setAdid(String adid) {
        if(adid.equals(this.adid)) 
            return;
        this.adid = adid; 
    }
    public void saveAdid(String adid) {
        if(adid.equals(this.adid)) 
            return;
        this.adid = adid;
        saveField("adid", adid);
    }

    // 国家
    public String getNation() { return this.nation; }
    public void setNation(String nation) {
        if(nation.equals(this.nation)) 
            return;
        this.nation = nation; 
    }
    public void saveNation(String nation) {
        if(nation.equals(this.nation)) 
            return;
        this.nation = nation;
        saveField("nation", nation);
    }



    @Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `open_id` = '").append(open_id == null ? null : open_id.replace("'","''")).append("',");
        sBuilder.append(" `username` = '").append(username == null ? null : username.replace("'","''")).append("',");
        sBuilder.append(" `ip` = '").append(ip == null ? null : ip.replace("'","''")).append("',");
        sBuilder.append(" `mac` = '").append(mac == null ? null : mac.replace("'","''")).append("',");
        sBuilder.append(" `loginTime` = '").append(loginTime).append("',");
        sBuilder.append(" `lastIp` = '").append(lastIp == null ? null : lastIp.replace("'","''")).append("',");
        sBuilder.append(" `lastMac` = '").append(lastMac == null ? null : lastMac.replace("'","''")).append("',");
        sBuilder.append(" `lastLoginTime` = '").append(lastLoginTime).append("',");
        sBuilder.append(" `banExpiredTime` = '").append(banExpiredTime).append("',");
        sBuilder.append(" `lastServerId` = '").append(lastServerId).append("',");
        sBuilder.append(" `lastClientVersion` = '").append(lastClientVersion == null ? null : lastClientVersion.replace("'","''")).append("',");
        sBuilder.append(" `adFrom` = '").append(adFrom == null ? null : adFrom.replace("'","''")).append("',");
        sBuilder.append(" `adFrom2` = '").append(adFrom2 == null ? null : adFrom2.replace("'","''")).append("',");
        sBuilder.append(" `regIp` = '").append(regIp == null ? null : regIp.replace("'","''")).append("',");
        sBuilder.append(" `regMac` = '").append(regMac == null ? null : regMac.replace("'","''")).append("',");
        sBuilder.append(" `regTime` = '").append(regTime).append("',");
        sBuilder.append(" `createTime` = '").append(createTime).append("',");
        sBuilder.append(" `adid` = '").append(adid == null ? null : adid.replace("'","''")).append("',");
        sBuilder.append(" `nation` = '").append(nation == null ? null : nation.replace("'","''")).append("',");
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `account` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`open_id` varchar(50) NOT NULL DEFAULT '' COMMENT '平台用户openid',"
                + "`username` varchar(128) NOT NULL DEFAULT '' COMMENT '账号名',"
                + "`ip` varchar(32) NOT NULL DEFAULT '' COMMENT '当前登录IP',"
                + "`mac` varchar(50) NOT NULL DEFAULT '' COMMENT '当前登录Mac地址',"
                + "`loginTime` int(11) NOT NULL DEFAULT '0' COMMENT '当前登录时间',"
                + "`lastIp` varchar(32) NOT NULL DEFAULT '' COMMENT '上次登录IP',"
                + "`lastMac` varchar(50) NOT NULL DEFAULT '' COMMENT '上次登录Mac',"
                + "`lastLoginTime` int(11) NOT NULL DEFAULT '0' COMMENT '上次登录日期',"
                + "`banExpiredTime` int(11) NOT NULL DEFAULT '0' COMMENT '封号过期时间',"
                + "`lastServerId` int(11) NOT NULL DEFAULT '0' COMMENT '最后登录的服务器ID',"
                + "`lastClientVersion` varchar(30) NOT NULL DEFAULT '' COMMENT '最后登录的客户端版本',"
                + "`adFrom` varchar(50) NOT NULL DEFAULT '' COMMENT '玩家渠道',"
                + "`adFrom2` varchar(50) NOT NULL DEFAULT '' COMMENT '玩家二级渠道',"
                + "`regIp` varchar(32) NOT NULL DEFAULT '' COMMENT '注册IP',"
                + "`regMac` varchar(50) NOT NULL DEFAULT '' COMMENT '注册Mac地址',"
                + "`regTime` int(11) NOT NULL DEFAULT '0' COMMENT '注册时间',"
                + "`createTime` bigint(20) NOT NULL DEFAULT '0' COMMENT '创建时间毫秒',"
                + "`adid` varchar(500) NOT NULL DEFAULT '' COMMENT '设备ID',"
                + "`nation` varchar(50) NOT NULL DEFAULT '' COMMENT '国家',"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='玩家账号信息表'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
