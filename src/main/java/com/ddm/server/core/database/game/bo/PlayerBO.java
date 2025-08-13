package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PlayerBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "accountID", comment = "玩家账号ID")
    private long accountID;
    @DataBaseField(type = "int(11)", fieldname = "sid", comment = "服务器id")
    private int sid;
    @DataBaseField(type = "varchar(50)", fieldname = "name", comment = "玩家名称/昵称")
    private String name;
    @DataBaseField(type = "int(11)", fieldname = "icon", comment = "头像(游客(0:玩家,1:游客))")
    private int icon;
    @DataBaseField(type = "int(11)", fieldname = "sex", comment = "性别 0：男，1：女")
    private int sex;
    @DataBaseField(type = "varchar(300)", fieldname = "headImageUrl", comment = "头像url地址")
    private String headImageUrl;
    @DataBaseField(type = "bigint(20)", fieldname = "createTime", comment = "账号创建时间毫秒")
    private long createTime;
    @DataBaseField(type = "int(11)", fieldname = "lv", comment = "等级(连续登陆天数)")
    private int lv;
    @DataBaseField(type = "int(11)", fieldname = "gmLevel", comment = "gm权限")
    private int gmLevel;
    @DataBaseField(type = "int(11)", fieldname = "vipLevel", comment = "vip等级(试玩用户)")
    private int vipLevel;
    @DataBaseField(type = "int(11)", fieldname = "vipExp", comment = "vip经验")
    private int vipExp;
    @DataBaseField(type = "int(11)", fieldname = "totalRecharge", comment = "累计充值, 统计玩家充值RMB")
    private int totalRecharge;
    @DataBaseField(type = "int(11)", fieldname = "crystal", comment = "钻石(兑换奖品积分)")
    private int crystal;
    @DataBaseField(type = "int(11)", fieldname = "gold", comment = "游戏币")
    private int gold;
    @DataBaseField(type = "int(11)", fieldname = "roomCard", comment = "房卡数量")
    private int roomCard;
    @DataBaseField(type = "int(11)", fieldname = "fastCard", comment = "闪电卷")
    private int fastCard;
    @DataBaseField(type = "int(11)", fieldname = "cheatTimes", comment = "作弊次数(每天首抽奖)")
    private int cheatTimes;
    @DataBaseField(type = "int(11)", fieldname = "banned_ChatExpiredTime", comment = "禁言过期时间")
    private int banned_ChatExpiredTime;
    @DataBaseField(type = "int(11)", fieldname = "banned_LoginExpiredTime", comment = "禁登过期时间")
    private int banned_LoginExpiredTime;
    @DataBaseField(type = "int(11)", fieldname = "bannedTimes", comment = "封号次数(连续登陆奖励领取记录)")
    private int bannedTimes;
    @DataBaseField(type = "int(11)", fieldname = "lastLogin", comment = "最近一次登陆時間")
    private int lastLogin;
    @DataBaseField(type = "int(11)", fieldname = "lastLogout", comment = "最近一次登出時間")
    private int lastLogout;
    @DataBaseField(type = "int(11)", fieldname = "currentGameType", comment ="当前的游戏类型")
    private int currentGameType;
    
    

	@DataBaseField(type = "int(11)", fieldname = "referer", comment ="推荐人")
    private int referer;
    @DataBaseField(type = "bigint(20)", fieldname = "familyID", comment = "工会ID")
    private long familyID = 10001;
    @DataBaseField(type = "int(11)", fieldname = "onelevel_agents_id", comment ="一级代理ID")
    private int onelevel_agents_id;
    @DataBaseField(type = "int(11)", fieldname = "top_agents_id", comment ="顶级代理ID")
    private int top_agents_id;
    
    @DataBaseField(type = "varchar(12)", fieldname = "realName", comment ="真实名字")
	private String realName;
    @DataBaseField(type = "varchar(50)", fieldname = "realNumber", comment ="真实号码")
	private String realNumber;

    @DataBaseField(type = "int(11)", fieldname = "zleRoomCard", comment = "zle后台房卡数量")
    private int zleRoomCard;
    @DataBaseField(type ="int(11)", fieldname ="real_referer",comment ="直接推荐人")
    private int real_referer;
    @DataBaseField(type = "varchar(255)", fieldname = "wx_unionid", comment = "微信ID")
    private String wx_unionid;
//    private String have_youxi;
    public PlayerBO() {
        id = 0;
        accountID = 0L;
        sid = 0;
        name = "";
        icon = 0;
        sex = 0;
        headImageUrl = "";
        createTime = 0L;
        lv = 0;
        gmLevel = 0;
        vipLevel = 0;
        vipExp = 0;
        totalRecharge = 0;
        crystal = 0;
        gold = 0;
        roomCard = 0;
        fastCard = 0;
        cheatTimes = 0;
        banned_ChatExpiredTime = 0;
        banned_LoginExpiredTime = 0;
        bannedTimes = 0;
        lastLogin = 0;
        lastLogout = 0;
        currentGameType = -1;
        referer = 0;
        familyID = 10001L;
        onelevel_agents_id = 0;
        top_agents_id = 0;
        realName = "";
        realNumber = "";
        zleRoomCard = 0;
        real_referer = 0;
        wx_unionid ="";
    }

    public PlayerBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        accountID = rs.getLong(2);
        sid = rs.getInt(3);
        name = rs.getString(4);
        icon = rs.getInt(5);
        sex = rs.getInt(6);
        headImageUrl = rs.getString(7);
        createTime = rs.getLong(8);
        lv = rs.getInt(9);
        gmLevel = rs.getInt(10);
        vipLevel = rs.getInt(11);
        vipExp = rs.getInt(12);
        totalRecharge = rs.getInt(13);
        crystal = rs.getInt(14);
        gold = rs.getInt(15);
        roomCard = rs.getInt(16);
        fastCard = rs.getInt(17);
        cheatTimes = rs.getInt(18);
        banned_ChatExpiredTime = rs.getInt(19);
        banned_LoginExpiredTime = rs.getInt(20);
        bannedTimes = rs.getInt(21);
        lastLogin = rs.getInt(22);
        lastLogout = rs.getInt(23);
        currentGameType = rs.getInt(24);
        referer = rs.getInt(25);
        familyID = rs.getLong(26);
        onelevel_agents_id = rs.getInt(27);
        top_agents_id = rs.getInt(28);
        realName = rs.getString(29);
        realNumber = rs.getString(30);
        zleRoomCard = rs.getInt(31);
        real_referer = rs.getInt(32);
        wx_unionid = rs.getString(33);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new PlayerBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return getId();
    }

    @Override
    public String getItemsName() {
        return "`id`, `accountID`, `sid`, `name`, `icon`, `sex`, `headImageUrl`, `createTime`, `lv`, `gmLevel`, `vipLevel`, `vipExp`, `totalRecharge`, `crystal`, `gold`, `roomCard`, `fastCard`, `cheatTimes`, `banned_ChatExpiredTime`, `banned_LoginExpiredTime`, `bannedTimes`, `lastLogin`, `lastLogout`,`currentGameType`,`referer`,`familyID`,`onelevel_agents_id`,`top_agents_id`,`realName`,`realNumber`,`zleRoomCard`,`real_referer`,`wx_unionid`";
    }

    @Override
    public String getTableName() {
        return "`player`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(accountID).append("', ");
        strBuf.append("'").append(sid).append("', ");
        strBuf.append("'").append(name == null ? null : name.replace("'","''")).append("', ");
        strBuf.append("'").append(icon).append("', ");
        strBuf.append("'").append(sex).append("', ");
        strBuf.append("'").append(headImageUrl == null ? null : headImageUrl.replace("'","''")).append("', ");
        strBuf.append("'").append(createTime).append("', ");
        strBuf.append("'").append(lv).append("', ");
        strBuf.append("'").append(gmLevel).append("', ");
        strBuf.append("'").append(vipLevel).append("', ");
        strBuf.append("'").append(vipExp).append("', ");
        strBuf.append("'").append(totalRecharge).append("', ");
        strBuf.append("'").append(crystal).append("', ");
        strBuf.append("'").append(gold).append("', ");
        strBuf.append("'").append(roomCard).append("', ");
        strBuf.append("'").append(fastCard).append("', ");
        strBuf.append("'").append(cheatTimes).append("', ");
        strBuf.append("'").append(banned_ChatExpiredTime).append("', ");
        strBuf.append("'").append(banned_LoginExpiredTime).append("', ");
        strBuf.append("'").append(bannedTimes).append("', ");
        strBuf.append("'").append(lastLogin).append("', ");
        strBuf.append("'").append(lastLogout).append("', ");
        strBuf.append("'").append(currentGameType).append("', ");
        strBuf.append("'").append(referer).append("', ");        
        strBuf.append("'").append(familyID).append("', ");    
        strBuf.append("'").append(onelevel_agents_id).append("', ");      
        strBuf.append("'").append(top_agents_id).append("', ");     
        strBuf.append("'").append(realName).append("', ");     
        strBuf.append("'").append(realNumber).append("', ");     
        strBuf.append("'").append(zleRoomCard).append("', ");   
        strBuf.append("'").append(real_referer).append("', ");     
        strBuf.append("'").append(wx_unionid == null ? null : wx_unionid.replace("'","''")).append("', ");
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

    // 玩家账号ID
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

    // 服务器id
    public int getSid() { return this.sid; }
    public void setSid(int sid) {
        if(sid==this.sid) 
            return;
        this.sid = sid; 
    }
    public void saveSid(int sid) {
        if(sid==this.sid) 
            return;
        this.sid = sid;
        saveField("sid", sid);
    }

    // 玩家名称/昵称
    public String getName() { return this.name; }
    public void setName(String name) {
        if(name.equals(this.name)) 
            return;
        this.name = name; 
    }
    public void saveName(String name) {
        if(name.equals(this.name)) 
            return;
        this.name = name;
        saveField("name", name);
    }

    // 头像
    public int getIcon() { return this.icon; }
    public void setIcon(int icon) {
        if(icon==this.icon) 
            return;
        this.icon = icon; 
    }
    public void saveIcon(int icon) {
        if(icon==this.icon) 
            return;
        this.icon = icon;
        saveField("icon", icon);
    }

    // 性别
    public int getSex() { return this.sex; }
    public void setSex(int sex) {
        if(sex==this.sex) 
            return;
        this.sex = sex; 
    }
    public void saveSex(int sex) {
        if(sex==this.sex) 
            return;
        this.sex = sex;
        saveField("sex", sex);
    }

    // 头像url地址
    public String getHeadImageUrl() { return this.headImageUrl; }
    public void setHeadImageUrl(String headImageUrl) {
        if(headImageUrl.equals(this.headImageUrl)) 
            return;
        this.headImageUrl = headImageUrl; 
    }
    public void saveHeadImageUrl(String headImageUrl) {
        if(headImageUrl.equals(this.headImageUrl)) 
            return;
        this.headImageUrl = headImageUrl;
        saveField("headImageUrl", headImageUrl);
    }

    // 账号创建时间毫秒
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

    // 等级
    public int getLv() { return this.lv; }
    public void setLv(int lv) {
        if(lv==this.lv) 
            return;
        this.lv = lv; 
    }
    public void saveLv(int lv) {
        if(lv==this.lv) 
            return;
        this.lv = lv;
        saveField("lv", lv);
    }

    // gm权限
    public int getGmLevel() { return this.gmLevel; }
    public void setGmLevel(int gmLevel) {
        if(gmLevel==this.gmLevel) 
            return;
        this.gmLevel = gmLevel; 
    }
    public void saveGmLevel(int gmLevel) {
        if(gmLevel==this.gmLevel) 
            return;
        this.gmLevel = gmLevel;
        saveField("gmLevel", gmLevel);
    }

    // vip等级
    public int getVipLevel() { return this.vipLevel; }
    public void setVipLevel(int vipLevel) {
        if(vipLevel==this.vipLevel) 
            return;
        this.vipLevel = vipLevel; 
    }
    public void saveVipLevel(int vipLevel) {
        if(vipLevel==this.vipLevel) 
            return;
        this.vipLevel = vipLevel;
        saveField("vipLevel", vipLevel);
    }

    // vip经验
    public int getVipExp() { return this.vipExp; }
    public void setVipExp(int vipExp) {
        if(vipExp==this.vipExp) 
            return;
        this.vipExp = vipExp; 
    }
    public void saveVipExp(int vipExp) {
        if(vipExp==this.vipExp) 
            return;
        this.vipExp = vipExp;
        saveField("vipExp", vipExp);
    }

    // 累计充值, 统计玩家充值RMB
    public int getTotalRecharge() { return this.totalRecharge; }
    public void setTotalRecharge(int totalRecharge) {
        if(totalRecharge==this.totalRecharge) 
            return;
        this.totalRecharge = totalRecharge; 
    }
    public void saveTotalRecharge(int totalRecharge) {
        if(totalRecharge==this.totalRecharge) 
            return;
        this.totalRecharge = totalRecharge;
        saveField("totalRecharge", totalRecharge);
    }

    // 钻石
    public int getCrystal() { return this.crystal; }
    public void setCrystal(int crystal) {
        if(crystal==this.crystal) 
            return;
        this.crystal = crystal; 
    }
    public void saveCrystal(int crystal) {
        if(crystal==this.crystal) 
            return;
        this.crystal = crystal;
        saveField("crystal", crystal);
    }

    // 游戏币
    public int getGold() { return this.gold; }
    public void setGold(int gold) {
        if(gold==this.gold) 
            return;
        this.gold = gold; 
    }
    public void saveGold(int gold) {
        if(gold==this.gold) 
            return;
        this.gold = gold;
        saveField("gold", gold);
    }

    // 房卡数量
    public int getRoomCard() { return this.roomCard; }
    public void setRoomCard(int roomCard) {
        if(roomCard==this.roomCard) 
            return;
        this.roomCard = roomCard; 
    }
    public void saveRoomCard(int roomCard) {
        if(roomCard==this.roomCard) 
            return;
        this.roomCard = roomCard;
        saveField("roomCard", roomCard);
    }

    // 闪电卷
    public int getFastCard() { return this.fastCard; }
    public void setFastCard(int fastCard) {
        if(fastCard==this.fastCard) 
            return;
        this.fastCard = fastCard; 
    }
    public void saveFastCard(int fastCard) {
        if(fastCard==this.fastCard) 
            return;
        this.fastCard = fastCard;
        saveField("fastCard", fastCard);
    }

    // 作弊次数
    public int getCheatTimes() { return this.cheatTimes; }
    public void setCheatTimes(int cheatTimes) {
        if(cheatTimes==this.cheatTimes) 
            return;
        this.cheatTimes = cheatTimes; 
    }
    public void saveCheatTimes(int cheatTimes) {
        if(cheatTimes==this.cheatTimes) 
            return;
        this.cheatTimes = cheatTimes;
        saveField("cheatTimes", cheatTimes);
    }

    // 禁言过期时间
    public int getBannedChatExpiredTime() { return this.banned_ChatExpiredTime; }
    public void setBannedChatExpiredTime(int banned_ChatExpiredTime) {
        if(banned_ChatExpiredTime==this.banned_ChatExpiredTime) 
            return;
        this.banned_ChatExpiredTime = banned_ChatExpiredTime; 
    }
    public void saveBannedChatExpiredTime(int banned_ChatExpiredTime) {
        if(banned_ChatExpiredTime==this.banned_ChatExpiredTime) 
            return;
        this.banned_ChatExpiredTime = banned_ChatExpiredTime;
        saveField("banned_ChatExpiredTime", banned_ChatExpiredTime);
    }

    // 禁登过期时间
    public int getBannedLoginExpiredTime() { return this.banned_LoginExpiredTime; }
    public void setBannedLoginExpiredTime(int banned_LoginExpiredTime) {
        if(banned_LoginExpiredTime==this.banned_LoginExpiredTime) 
            return;
        this.banned_LoginExpiredTime = banned_LoginExpiredTime; 
    }
    public void saveBannedLoginExpiredTime(int banned_LoginExpiredTime) {
        if(banned_LoginExpiredTime==this.banned_LoginExpiredTime) 
            return;
        this.banned_LoginExpiredTime = banned_LoginExpiredTime;
        saveField("banned_LoginExpiredTime", banned_LoginExpiredTime);
    }

    // 封号次数
    public int getBannedTimes() { return this.bannedTimes; }
    public void setBannedTimes(int bannedTimes) {
        if(bannedTimes==this.bannedTimes) 
            return;
        this.bannedTimes = bannedTimes; 
    }
    public void saveBannedTimes(int bannedTimes) {
        if(bannedTimes==this.bannedTimes) 
            return;
        this.bannedTimes = bannedTimes;
        saveField("bannedTimes", bannedTimes);
    }

    // 最近一次登陆時間
    public int getLastLogin() { return this.lastLogin; }
    public void setLastLogin(int lastLogin) {
        if(lastLogin==this.lastLogin) 
            return;
        this.lastLogin = lastLogin; 
    }
    public void saveLastLogin(int lastLogin) {
        if(lastLogin==this.lastLogin) 
            return;
        this.lastLogin = lastLogin;
        saveField("lastLogin", lastLogin);
    }

    // 最近一次登出時間
    public int getLastLogout() { return this.lastLogout; }
    public void setLastLogout(int lastLogout) {
        if(lastLogout==this.lastLogout) 
            return;
        this.lastLogout = lastLogout; 
    }
    public void saveLastLogout(int lastLogout) {
        if(lastLogout==this.lastLogout) 
            return;
        this.lastLogout = lastLogout;
        saveField("lastLogout", lastLogout);
    }



    public int getCurrentGameType() { return currentGameType; }
	public void setCurrentGameType(int currentGameType) {
		if (currentGameType == this.currentGameType)
			return;
		this.currentGameType = currentGameType;
	}
    public void savecurrentGameType(int currentGameType) {
        if(currentGameType==this.currentGameType) 
            return;
        this.currentGameType = currentGameType;
        saveField("currentGameType", currentGameType);
    }
	
    
    
    //
	public int getReferer() {
		return referer;
	}
	public void setReferer(int referer) {
		if (referer == this.referer)
			return;
		this.referer = referer;	
	}
	
	public void saveReferer(int referer) {
		if (referer == this.referer)
			return;
		this.referer = referer;	
		saveField("referer", referer);
	}

	public long getFamilyID() {
		return familyID;
	}
	
	public void setFamilyID(long familyID) {
		if (familyID == this.familyID)
			return;
		this.familyID = familyID;	
	}
	public void saveFamilyID(long familyID) {
		if (familyID == this.familyID)
			return;
		this.familyID = familyID;	
		saveField("familyID", familyID);
	}
	
	public int getOnelevel_agents_id() {
		return onelevel_agents_id;
	}
	public void setOnelevel_agents_id(int onelevel_agents_id) {
		if (onelevel_agents_id == this.onelevel_agents_id)
			return;
		this.onelevel_agents_id = onelevel_agents_id;
	}
	public void saveOnelevel_agents_id(int onelevel_agents_id) {
		if (onelevel_agents_id == this.onelevel_agents_id)
			return;
		this.onelevel_agents_id = onelevel_agents_id;
		saveField("onelevel_agents_id", onelevel_agents_id);
	}

	public int getTop_agents_id() {
		return top_agents_id;
	}

	public void setTop_agents_id(int top_agents_id) {
		if (top_agents_id == this.top_agents_id)
			return;
		this.top_agents_id = top_agents_id;
	}

	public void saveTop_agents_id(int top_agents_id) {
		if (top_agents_id == this.top_agents_id)
			return;
		this.top_agents_id = top_agents_id;
		saveField("top_agents_id", top_agents_id);
	}

    

	public String getRealName() {
		return realName;
	}

	public void setRealName(String realName) {
		if (realName .equals(this.realName))
			return;
		this.realName = realName;
	}

	public void saveRealName(String realName) {
		if (realName.equals(this.realName))
			return;
		this.realName = realName;
		saveField("realName", realName);
	}
	
	public String getRealNumber() {
		return realNumber;
	}

	public void setRealNumber(String realNumber) {
		if (realNumber.equals( this.realNumber))
			return;
		this.realNumber = realNumber;
	}
	
	public void saveRealNumber(String realNumber) {
		if (realNumber.equals(this.realNumber))
			return;
		this.realNumber = realNumber;
		saveField("realNumber", realNumber);
	}
	
	
	

	public int getZleRoomCard() {
		return zleRoomCard;
	}

	public void setZleRoomCard(int zleRoomCard) {
		if (zleRoomCard == this.zleRoomCard)
			return;
		this.zleRoomCard = zleRoomCard;
	}
	
	public void saveZleRoomCard(int zleRoomCard) {
		if (zleRoomCard == this.zleRoomCard)
			return;
		this.zleRoomCard = zleRoomCard;
		saveField("zleRoomCard", zleRoomCard);
	}
	
	
	

	public int getReal_referer() {
		return real_referer;
	}

	public void setReal_referer(int real_referer) {
		if (this.real_referer == real_referer)
			return;
		this.real_referer = real_referer;	
		}
	
	public void saveReal_referer(int real_referer) {
		if (this.real_referer == real_referer)
			return;
		this.real_referer = real_referer;
		saveField("real_referer", real_referer);
	}

	
	
	public String getWx_unionid() {
		return wx_unionid;
	}

	public void setWx_unionid(String wx_unionid) {
		if (this.wx_unionid.equals(wx_unionid))
			return;
		this.wx_unionid = wx_unionid;
	}
	
	public void saveWx_unionid(String wx_unionid) {
		if (this.wx_unionid.equals(wx_unionid))
			return;
		this.wx_unionid = wx_unionid;
		saveField("wx_unionid", wx_unionid);
	}


	@Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `accountID` = '").append(accountID).append("',");
        sBuilder.append(" `sid` = '").append(sid).append("',");
        sBuilder.append(" `name` = '").append(name == null ? null : name.replace("'","''")).append("',");
        sBuilder.append(" `icon` = '").append(icon).append("',");
        sBuilder.append(" `sex` = '").append(sex).append("',");
        sBuilder.append(" `headImageUrl` = '").append(headImageUrl == null ? null : headImageUrl.replace("'","''")).append("',");
        sBuilder.append(" `createTime` = '").append(createTime).append("',");
        sBuilder.append(" `lv` = '").append(lv).append("',");
        sBuilder.append(" `gmLevel` = '").append(gmLevel).append("',");
        sBuilder.append(" `vipLevel` = '").append(vipLevel).append("',");
        sBuilder.append(" `vipExp` = '").append(vipExp).append("',");
        sBuilder.append(" `totalRecharge` = '").append(totalRecharge).append("',");
        sBuilder.append(" `crystal` = '").append(crystal).append("',");
        sBuilder.append(" `gold` = '").append(gold).append("',");
        sBuilder.append(" `roomCard` = '").append(roomCard).append("',");
        sBuilder.append(" `fastCard` = '").append(fastCard).append("',");
        sBuilder.append(" `cheatTimes` = '").append(cheatTimes).append("',");
        sBuilder.append(" `banned_ChatExpiredTime` = '").append(banned_ChatExpiredTime).append("',");
        sBuilder.append(" `banned_LoginExpiredTime` = '").append(banned_LoginExpiredTime).append("',");
        sBuilder.append(" `bannedTimes` = '").append(bannedTimes).append("',");
        sBuilder.append(" `lastLogin` = '").append(lastLogin).append("',");
        sBuilder.append(" `lastLogout` = '").append(lastLogout).append("',");
        sBuilder.append(" `currentGameType` = '").append(currentGameType).append("',");
        sBuilder.append(" `referer` = '").append(referer).append("',");
        sBuilder.append(" `familyID` = '").append(familyID).append("',");
        sBuilder.append(" `onelevel_agents_id` = '").append(onelevel_agents_id).append("',");
        sBuilder.append(" `top_agents_id` = '").append(top_agents_id).append("',");
        sBuilder.append(" `realName` = '").append(realName).append("',");
        sBuilder.append(" `realNumber` = '").append(realNumber).append("',");
        sBuilder.append(" `zleRoomCard` = '").append(zleRoomCard).append("',");
        sBuilder.append(" `real_referer` = '").append(real_referer).append("',");
        sBuilder.append(" `wx_unionid` = '").append(wx_unionid == null ? null : wx_unionid.replace("'","''")).append("',");


        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `player` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`accountID` bigint(20) NOT NULL DEFAULT '0' COMMENT '玩家账号ID',"
                + "`sid` int(11) NOT NULL DEFAULT '0' COMMENT '服务器id',"
                + "`name` varchar(50) NOT NULL DEFAULT '' COMMENT '玩家名称/昵称',"
                + "`icon` int(11) NOT NULL DEFAULT '0' COMMENT '头像',"
                + "`sex` int(11) NOT NULL DEFAULT '0' COMMENT '性别',"
                + "`headImageUrl` varchar(300) NOT NULL DEFAULT '' COMMENT '头像url地址',"
                + "`createTime` bigint(20) NOT NULL DEFAULT '0' COMMENT '账号创建时间毫秒',"
                + "`lv` int(11) NOT NULL DEFAULT '0' COMMENT '等级',"
                + "`gmLevel` int(11) NOT NULL DEFAULT '0' COMMENT 'gm权限',"
                + "`vipLevel` int(11) NOT NULL DEFAULT '0' COMMENT 'vip等级',"
                + "`vipExp` int(11) NOT NULL DEFAULT '0' COMMENT 'vip经验',"
                + "`totalRecharge` int(11) NOT NULL DEFAULT '0' COMMENT '累计充值, 统计玩家充值RMB',"
                + "`crystal` int(11) NOT NULL DEFAULT '0' COMMENT '钻石',"
                + "`gold` int(11) NOT NULL DEFAULT '0' COMMENT '游戏币',"
                + "`roomCard` int(11) NOT NULL DEFAULT '0' COMMENT '房卡数量',"
                + "`fastCard` int(11) NOT NULL DEFAULT '0' COMMENT '闪电卷',"
                + "`cheatTimes` int(11) NOT NULL DEFAULT '0' COMMENT '作弊次数',"
                + "`banned_ChatExpiredTime` int(11) NOT NULL DEFAULT '0' COMMENT '禁言过期时间',"
                + "`banned_LoginExpiredTime` int(11) NOT NULL DEFAULT '0' COMMENT '禁登过期时间',"
                + "`bannedTimes` int(11) NOT NULL DEFAULT '0' COMMENT '封号次数',"
                + "`lastLogin` int(11) NOT NULL DEFAULT '0' COMMENT '最近一次登陆時間',"
                + "`lastLogout` int(11) NOT NULL DEFAULT '0' COMMENT '最近一次登出時間',"
                + "`currentGameType` int(11) NOT NULL DEFAULT '-1' COMMENT '当前的游戏类型',"
                
                + "`referer` int(11) NOT NULL DEFAULT '0' COMMENT '推荐人',"
                + "`familyID` bigint(20) NOT NULL DEFAULT '10001' COMMENT '工会ID',"
                + "`onelevel_agents_id` int(11) NOT NULL DEFAULT '0' COMMENT '一级代理ID',"
                + "`top_agents_id` int(11) NOT NULL DEFAULT '0' COMMENT '顶级代理ID',"
                
                + "`realName` varchar(12) NOT NULL DEFAULT '' COMMENT '真实名字',"
                + "`realNumber` varchar(50) NOT NULL DEFAULT '' COMMENT '真实号码',"
                
                + "`zleRoomCard` int(11) NOT NULL DEFAULT '0' COMMENT 'zle后台房卡数量',"
                + "`real_referer` int(11) NOT NULL DEFAULT '0' COMMENT '直接推荐人',"
                + "`wx_unionid` varchar(255) NOT NULL DEFAULT '' COMMENT '微信ID',"

                
                + "KEY `accountID` (`accountID`),"
                + "INDEX `name` (`name`) USING BTREE," 
                +	"KEY `wx_unionid` (`wx_unionid`),"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='玩家信息表'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
