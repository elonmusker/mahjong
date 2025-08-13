package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class FamilyBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "familyID", comment = "工会ID")
    private long familyID;
    @DataBaseField(type = "int(11)", fieldname = "proxyID", comment = "代理ID")
    private int proxyID;
    @DataBaseField(type = "int(11)", fieldname = "sid", comment = "服务器id")
    private int sid;
    @DataBaseField(type = "varchar(20)", fieldname = "name", comment = "工会名")
    private String name;
    @DataBaseField(type = "bigint(20)", fieldname = "createTime", comment = "创建时间毫秒")
    private long createTime;
    @DataBaseField(type = "bigint(20)", fieldname = "ownerPid", comment = "会长ID")
    private long ownerPid;
    @DataBaseField(type = "bigint(20)", size = 10, fieldname = "vicePidList", comment = "副会长ID列表")
    private List<Long> vicePidList;
    @DataBaseField(type = "bigint(20)", fieldname = "totalRMB", comment = "累计充值")
    private long totalRMB;
    @DataBaseField(type ="int(11)",fieldname = "gameType", comment = "游戏类型")
    private int gameType;
    @DataBaseField(type = "int(11)", fieldname = "state", comment = "工会状态")
    private int state;
    @DataBaseField(type = "bigint(20)", fieldname = "yDayPid", comment = "昨日最佳牌型玩家ID")
    private long yDayPid;
    @DataBaseField(type = "int(11)", fieldname = "yDayHuType", comment = "昨日胡类型")
    private int yDayHuType;
    @DataBaseField(type = "int(11)", fieldname = "yDayPoint", comment = "昨日获得积分")
    private int yDayPoint;
    @DataBaseField(type = "int(11)", fieldname = "yDayZhongMa", comment = "昨日中码")
    private int yDayZhongMa;
    @DataBaseField(type = "int(11)", size = 14, fieldname = "yDayShouCard", comment = "昨日手牌")
    private List<Integer> yDayShouCard;
    @DataBaseField(type = "int(11)", fieldname = "yDayHuCard", comment = "昨日胡的牌")
    private int yDayHuCard;
    @DataBaseField(type = "varchar(150)", fieldname = "yDayPublicCardListString", comment = "昨日publicCardList字符串形式")
    private String yDayPublicCardListString;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "最佳牌型玩家ID")
    private long pid;
    @DataBaseField(type = "int(11)", fieldname = "huType", comment = "胡类型")
    private int huType;
    @DataBaseField(type = "int(11)", fieldname = "point", comment = "获得积分")
    private int point;
    @DataBaseField(type = "int(11)", fieldname = "zhongMa", comment = "中码")
    private int zhongMa;
    @DataBaseField(type = "int(11)", size = 14, fieldname = "shouCard", comment = "手牌")
    private List<Integer> shouCard;
    @DataBaseField(type = "int(11)", fieldname = "huCard", comment = "胡的牌")
    private int huCard;
    @DataBaseField(type = "varchar(150)", fieldname = "publicCardListString", comment = "publicCardList字符串形式")
    private String publicCardListString;

    @DataBaseField(type = "int(11)", fieldname = "huizhang_id", comment = "会长ID")
    private int huizhang_id;
    @DataBaseField(type = "int(11)", fieldname = "fencheng", comment = "分成")
    private int fencheng;
    @DataBaseField(type = "varchar(255)", fieldname = "shoukuanzhanghao", comment = "收款账号")
    private String shoukuanzhanghao;
    @DataBaseField(type = "varchar(255)", fieldname = "shoukuanren", comment = "收款人")
    private String shoukuanren;
    @DataBaseField(type = "varchar(255)", fieldname = "beizhu", comment = "备注")
    private String beizhu;
    @DataBaseField(type = "varchar(255)", fieldname = "have_youxi", comment = "游戏表")
    private String have_youxi;
    @DataBaseField(type = "int(11)", fieldname = "onelevel_agents_id", comment = "一级代理")
    private int onelevel_agents_id;
    @DataBaseField(type = "int(11)", fieldname = "top_agents_id", comment = "顶级代理")
    private int top_agents_id;
    @DataBaseField(type = "int(11)", fieldname = "min_tixian", comment = "最小提现")
    private int min_tixian;
    
    public FamilyBO() {
        id = 0;
        familyID = 0L;
        proxyID = 0;
        sid = 0;
        name = "";
        createTime = 0L;
        ownerPid = 0L;
        vicePidList = new ArrayList<>(10);
        for (int i = 0; i < 10; ++i) {
            vicePidList.add(0L);
        }
        totalRMB = 0L;
        gameType = 0;
        state = 0;
        yDayPid = 0L;
        yDayHuType = 0;
        yDayPoint = 0;
        yDayZhongMa = 0;
        yDayShouCard = new ArrayList<>(14);
        for (int i = 0; i < 14; ++i) {
            yDayShouCard.add(0);
        }
        yDayHuCard = 0;
        yDayPublicCardListString = "";
        pid = 0L;
        huType = 0;
        point = 0;
        zhongMa = 0;
        shouCard = new ArrayList<>(14);
        for (int i = 0; i < 14; ++i) {
            shouCard.add(0);
        }
        huCard = 0;
        publicCardListString = "";
        
        huizhang_id = 0;
        fencheng = 0;
        shoukuanzhanghao = "";
        shoukuanren ="";
        beizhu = "";
        have_youxi = "";
        onelevel_agents_id =0;
        top_agents_id = 0;
        min_tixian = 0;


        
    }


	public FamilyBO(ResultSet rs) throws Exception {
        id = rs.getLong(1);
        familyID = rs.getLong(2);
        proxyID = rs.getInt(3);
        sid = rs.getInt(4);
        name = rs.getString(5);
        createTime = rs.getLong(6);
        ownerPid = rs.getLong(7);
        vicePidList = new ArrayList<>(10);
        for (int i = 0; i < 10; ++i) {
            vicePidList.add(rs.getLong(i + 8));
        }
        totalRMB = rs.getLong(18);
        gameType = rs.getInt(19);
        state = rs.getInt(20);
        yDayPid = rs.getLong(21);
        yDayHuType = rs.getInt(22);
        yDayPoint = rs.getInt(23);
        yDayZhongMa = rs.getInt(24);
        yDayShouCard = new ArrayList<>(14);
        for (int i = 0; i < 14; ++i) {
            yDayShouCard.add(rs.getInt(i + 25));
        }
        yDayHuCard = rs.getInt(39);
        yDayPublicCardListString = rs.getString(40);
        pid = rs.getLong(41);
        huType = rs.getInt(42);
        point = rs.getInt(43);
        zhongMa = rs.getInt(44);
        shouCard = new ArrayList<>(14);
        for (int i = 0; i < 14; ++i) {
            shouCard.add(rs.getInt(i + 45));
        }
        huCard = rs.getInt(59);
        publicCardListString = rs.getString(60);
        
        huizhang_id = rs.getInt(61);
        fencheng = rs.getInt(62);
        shoukuanzhanghao = rs.getString(63);       
        shoukuanren = rs.getString(64);
        beizhu = rs.getString(65);
        have_youxi = rs.getString(66);
        onelevel_agents_id = rs.getInt(67);
        top_agents_id = rs.getInt(68);
        min_tixian = rs.getInt(69);

    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new FamilyBO(rs));
    }

    @Override
    public long getAsynTaskTag() {
        return 0;
    }

    @Override
    public String getItemsName() {
        return "`id`, `familyID`, `proxyID`, `sid`, `name`, "
        		+ " `createTime`, `ownerPid`, `vicePidList_0`, "
        		+ " `vicePidList_1`, `vicePidList_2`, `vicePidList_3`, "
        		+ " `vicePidList_4`, `vicePidList_5`, `vicePidList_6`, "
        		+ " `vicePidList_7`, `vicePidList_8`, `vicePidList_9`, "
        		+ " `totalRMB`,`gameType`, `state`, `yDayPid`, `yDayHuType`, "
        		+ " `yDayPoint`, `yDayZhongMa`, `yDayShouCard_0`, "
        		+ " `yDayShouCard_1`, `yDayShouCard_2`, `yDayShouCard_3`,"
        		+ " `yDayShouCard_4`, `yDayShouCard_5`, `yDayShouCard_6`,"
        		+ " `yDayShouCard_7`, `yDayShouCard_8`, `yDayShouCard_9`, "
        		+ " `yDayShouCard_10`, `yDayShouCard_11`, `yDayShouCard_12`,"
        		+ " `yDayShouCard_13`, `yDayHuCard`, `yDayPublicCardListString`,"
        		+ " `pid`, `huType`, `point`, `zhongMa`, `shouCard_0`, `shouCard_1`,"
        		+ " `shouCard_2`, `shouCard_3`, `shouCard_4`, `shouCard_5`, `shouCard_6`,"
        		+ " `shouCard_7`, `shouCard_8`, `shouCard_9`, `shouCard_10`, `shouCard_11`,"
        		+ " `shouCard_12`, `shouCard_13`, `huCard`, `publicCardListString`,"
        		+ " `huizhang_id`,`fencheng`,`shoukuanzhanghao`,`shoukuanren`,"
        		+ " `beizhu`,`have_youxi`,`onelevel_agents_id`,`top_agents_id`,`min_tixian`";
    }
    


    @Override
    public String getTableName() {
        return "`family`";
    }

    @Override
    public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(familyID).append("', ");
        strBuf.append("'").append(proxyID).append("', ");
        strBuf.append("'").append(sid).append("', ");
        strBuf.append("'").append(name == null ? null : name.replace("'","''")).append("', ");
        strBuf.append("'").append(createTime).append("', ");
        strBuf.append("'").append(ownerPid).append("', ");
        for (int i = 0; i < vicePidList.size(); ++i) {
            strBuf.append("'").append(vicePidList.get(i)).append("', ");
        }
        strBuf.append("'").append(totalRMB).append("', ");
        strBuf.append("'").append(state).append("', ");
        strBuf.append("'").append(gameType).append("', ");
        strBuf.append("'").append(yDayPid).append("', ");
        strBuf.append("'").append(yDayHuType).append("', ");
        strBuf.append("'").append(yDayPoint).append("', ");
        strBuf.append("'").append(yDayZhongMa).append("', ");
        for (int i = 0; i < yDayShouCard.size(); ++i) {
            strBuf.append("'").append(yDayShouCard.get(i)).append("', ");
        }
        strBuf.append("'").append(yDayHuCard).append("', ");
        strBuf.append("'").append(yDayPublicCardListString == null ? null : yDayPublicCardListString.replace("'","''")).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(huType).append("', ");
        strBuf.append("'").append(point).append("', ");
        strBuf.append("'").append(zhongMa).append("', ");
        for (int i = 0; i < shouCard.size(); ++i) {
            strBuf.append("'").append(shouCard.get(i)).append("', ");
        }
        strBuf.append("'").append(huCard).append("', ");
        strBuf.append("'").append(publicCardListString == null ? null : publicCardListString.replace("'","''")).append("', ");

        
        strBuf.append("'").append(huizhang_id).append("', ");
        strBuf.append("'").append(fencheng).append("', ");
        strBuf.append("'").append(shoukuanzhanghao).append("', ");
        strBuf.append("'").append(shoukuanren).append("', ");
        strBuf.append("'").append(beizhu).append("', ");
        strBuf.append("'").append(have_youxi).append("', ");
        strBuf.append("'").append(onelevel_agents_id).append("', ");
        strBuf.append("'").append(top_agents_id).append("', ");        
        strBuf.append("'").append(min_tixian).append("', ");

        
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

    // 工会ID
    public long getFamilyID() { return this.familyID; }
    public void setFamilyID(long familyID) {
        if(familyID==this.familyID) 
            return;
        this.familyID = familyID; 
    }
    public void saveFamilyID(long familyID) {
        if(familyID==this.familyID) 
            return;
        this.familyID = familyID;
        saveField("familyID", familyID);
    }

    // 代理ID
    public int getProxyID() { return this.proxyID; }
    public void setProxyID(int proxyID) {
        if(proxyID==this.proxyID) 
            return;
        this.proxyID = proxyID; 
    }
    public void saveProxyID(int proxyID) {
        if(proxyID==this.proxyID) 
            return;
        this.proxyID = proxyID;
        saveField("proxyID", proxyID);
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

    // 工会名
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

    // 会长ID
    public long getOwnerPid() { return this.ownerPid; }
    public void setOwnerPid(long ownerPid) {
        if(ownerPid==this.ownerPid) 
            return;
        this.ownerPid = ownerPid; 
    }
    public void saveOwnerPid(long ownerPid) {
        if(ownerPid==this.ownerPid) 
            return;
        this.ownerPid = ownerPid;
        saveField("ownerPid", ownerPid);
    }

    // 副会长ID列表
    public int getVicePidListSize() { return this.vicePidList.size(); }
    public List<Long> getVicePidListAll() { return new ArrayList<>(vicePidList); }
    public void setVicePidListAll(long value) { for (int i = 0; i < this.vicePidList.size(); ++i) this.vicePidList.set(i, value); }
    public void saveVicePidListAll(long value) { setVicePidListAll(value); saveAll(); }
    public long getVicePidList(int index) { return this.vicePidList.get(index); }
    public void setVicePidList(int index, long value) {
        if(value==this.vicePidList.get(index))
            return;
        this.vicePidList.set(index, value);
    }
    public void saveVicePidList(int index, long value) {
        if(value==this.vicePidList.get(index))
            return;
        this.vicePidList.set(index, value);
        saveField("vicePidList_" + index, this.vicePidList.get(index));
    }

    // 累计充值
    public long getTotalRMB() { return this.totalRMB; }
    public void setTotalRMB(long totalRMB) {
        if(totalRMB==this.totalRMB) 
            return;
        this.totalRMB = totalRMB; 
    }
    public void saveTotalRMB(long totalRMB) {
        if(totalRMB==this.totalRMB) 
            return;
        this.totalRMB = totalRMB;
        saveField("totalRMB", totalRMB);
    }

    public int getGameType() {return this.gameType;}
    public void setGameType(int gameType) {
    	if (gameType == this.gameType)
    		return;
    	this.gameType = gameType;
    }
    public void saveGameType(int gameType) {
    	if (gameType == this.gameType) 
    		return;
    	this.gameType = gameType;
    	saveField("gameType", gameType);
    }
    
    // 工会状态
    public int getState() { return this.state; }
    public void setState(int state) {
        if(state==this.state) 
            return;
        this.state = state; 
    }
    public void saveState(int state) {
        if(state==this.state) 
            return;
        this.state = state;
        saveField("state", state);
    }

    // 昨日最佳牌型玩家ID
    public long getYDayPid() { return this.yDayPid; }
    public void setYDayPid(long yDayPid) {
        if(yDayPid==this.yDayPid) 
            return;
        this.yDayPid = yDayPid; 
    }
    public void saveYDayPid(long yDayPid) {
        if(yDayPid==this.yDayPid) 
            return;
        this.yDayPid = yDayPid;
        saveField("yDayPid", yDayPid);
    }

    // 昨日胡类型
    public int getYDayHuType() { return this.yDayHuType; }
    public void setYDayHuType(int yDayHuType) {
        if(yDayHuType==this.yDayHuType) 
            return;
        this.yDayHuType = yDayHuType; 
    }
    public void saveYDayHuType(int yDayHuType) {
        if(yDayHuType==this.yDayHuType) 
            return;
        this.yDayHuType = yDayHuType;
        saveField("yDayHuType", yDayHuType);
    }

    // 昨日获得积分
    public int getYDayPoint() { return this.yDayPoint; }
    public void setYDayPoint(int yDayPoint) {
        if(yDayPoint==this.yDayPoint) 
            return;
        this.yDayPoint = yDayPoint; 
    }
    public void saveYDayPoint(int yDayPoint) {
        if(yDayPoint==this.yDayPoint) 
            return;
        this.yDayPoint = yDayPoint;
        saveField("yDayPoint", yDayPoint);
    }

    // 昨日中码
    public int getYDayZhongMa() { return this.yDayZhongMa; }
    public void setYDayZhongMa(int yDayZhongMa) {
        if(yDayZhongMa==this.yDayZhongMa) 
            return;
        this.yDayZhongMa = yDayZhongMa; 
    }
    public void saveYDayZhongMa(int yDayZhongMa) {
        if(yDayZhongMa==this.yDayZhongMa) 
            return;
        this.yDayZhongMa = yDayZhongMa;
        saveField("yDayZhongMa", yDayZhongMa);
    }

    // 昨日手牌
    public int getYDayShouCardSize() { return this.yDayShouCard.size(); }
    public List<Integer> getYDayShouCardAll() { return new ArrayList<>(yDayShouCard); }
    public void setYDayShouCardAll(int value) { for (int i = 0; i < this.yDayShouCard.size(); ++i) this.yDayShouCard.set(i, value); }
    public void saveYDayShouCardAll(int value) { setYDayShouCardAll(value); saveAll(); }
    public int getYDayShouCard(int index) { return this.yDayShouCard.get(index); }
    public void setYDayShouCard(int index, int value) {
        if(value==this.yDayShouCard.get(index))
            return;
        this.yDayShouCard.set(index, value);
    }
    public void saveYDayShouCard(int index, int value) {
        if(value==this.yDayShouCard.get(index))
            return;
        this.yDayShouCard.set(index, value);
        saveField("yDayShouCard_" + index, this.yDayShouCard.get(index));
    }

    // 昨日胡的牌
    public int getYDayHuCard() { return this.yDayHuCard; }
    public void setYDayHuCard(int yDayHuCard) {
        if(yDayHuCard==this.yDayHuCard) 
            return;
        this.yDayHuCard = yDayHuCard; 
    }
    public void saveYDayHuCard(int yDayHuCard) {
        if(yDayHuCard==this.yDayHuCard) 
            return;
        this.yDayHuCard = yDayHuCard;
        saveField("yDayHuCard", yDayHuCard);
    }

    // 昨日publicCardList字符串形式
    public String getYDayPublicCardListString() { return this.yDayPublicCardListString; }
    public void setYDayPublicCardListString(String yDayPublicCardListString) {
        if(yDayPublicCardListString.equals(this.yDayPublicCardListString)) 
            return;
        this.yDayPublicCardListString = yDayPublicCardListString; 
    }
    public void saveYDayPublicCardListString(String yDayPublicCardListString) {
        if(yDayPublicCardListString.equals(this.yDayPublicCardListString)) 
            return;
        this.yDayPublicCardListString = yDayPublicCardListString;
        saveField("yDayPublicCardListString", yDayPublicCardListString);
    }

    // 最佳牌型玩家ID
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

    // 胡类型
    public int getHuType() { return this.huType; }
    public void setHuType(int huType) {
        if(huType==this.huType) 
            return;
        this.huType = huType; 
    }
    public void saveHuType(int huType) {
        if(huType==this.huType) 
            return;
        this.huType = huType;
        saveField("huType", huType);
    }

    // 获得积分
    public int getPoint() { return this.point; }
    public void setPoint(int point) {
        if(point==this.point) 
            return;
        this.point = point; 
    }
    public void savePoint(int point) {
        if(point==this.point) 
            return;
        this.point = point;
        saveField("point", point);
    }

    // 中码
    public int getZhongMa() { return this.zhongMa; }
    public void setZhongMa(int zhongMa) {
        if(zhongMa==this.zhongMa) 
            return;
        this.zhongMa = zhongMa; 
    }
    public void saveZhongMa(int zhongMa) {
        if(zhongMa==this.zhongMa) 
            return;
        this.zhongMa = zhongMa;
        saveField("zhongMa", zhongMa);
    }

    // 手牌
    public int getShouCardSize() { return this.shouCard.size(); }
    public List<Integer> getShouCardAll() { return new ArrayList<>(shouCard); }
    public void setShouCardAll(int value) { for (int i = 0; i < this.shouCard.size(); ++i) this.shouCard.set(i, value); }
    public void saveShouCardAll(int value) { setShouCardAll(value); saveAll(); }
    public int getShouCard(int index) { return this.shouCard.get(index); }
    public void setShouCard(int index, int value) {
        if(value==this.shouCard.get(index))
            return;
        this.shouCard.set(index, value);
    }
    public void saveShouCard(int index, int value) {
        if(value==this.shouCard.get(index))
            return;
        this.shouCard.set(index, value);
        saveField("shouCard_" + index, this.shouCard.get(index));
    }

    // 胡的牌
    public int getHuCard() { return this.huCard; }
    public void setHuCard(int huCard) {
        if(huCard==this.huCard) 
            return;
        this.huCard = huCard; 
    }
    public void saveHuCard(int huCard) {
        if(huCard==this.huCard) 
            return;
        this.huCard = huCard;
        saveField("huCard", huCard);
    }

    public int getHuizhang_id() {
		return huizhang_id;
	}


	// publicCardList字符串形式
    public String getPublicCardListString() { return this.publicCardListString; }
    public void setPublicCardListString(String publicCardListString) {
        if(publicCardListString.equals(this.publicCardListString)) 
            return;
        this.publicCardListString = publicCardListString; 
    }
    public void savePublicCardListString(String publicCardListString) {
        if(publicCardListString.equals(this.publicCardListString)) 
            return;
        this.publicCardListString = publicCardListString;
        saveField("publicCardListString", publicCardListString);
    }

    
    
    public int getOnelevel_agents_id() {
		return onelevel_agents_id;
	}

	public void setOnelevel_agents_id(int onelevel_agents_id) {
        if(onelevel_agents_id==this.onelevel_agents_id) 
            return;
		this.onelevel_agents_id = onelevel_agents_id;
	}
	
	public void saveOnelevel_agents_id(int onelevel_agents_id) {
        if(onelevel_agents_id==this.onelevel_agents_id) 
            return;
		this.onelevel_agents_id = onelevel_agents_id;
		saveField("onelevel_agents_id", onelevel_agents_id);
	}

	public int getTop_agents_id() {
		return top_agents_id;
	}

	public void setTop_agents_id(int top_agents_id) {
        if(top_agents_id==this.top_agents_id) 
            return;
		this.top_agents_id = top_agents_id;
	}

	
	
	public String getBeizhu() {
		return beizhu;
	}


	public void saveTop_agents_id(int top_agents_id) {
        if(top_agents_id==this.top_agents_id) 
            return;
        this.top_agents_id = top_agents_id;
		saveField("top_agents_id", top_agents_id);
	}

    public String getHave_youxi() {
		return have_youxi;
	}


	public void setHave_youxi(String have_youxi) {
		this.have_youxi = have_youxi;
	}


	@Override
    protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `familyID` = '").append(familyID).append("',");
        sBuilder.append(" `proxyID` = '").append(proxyID).append("',");
        sBuilder.append(" `sid` = '").append(sid).append("',");
        sBuilder.append(" `name` = '").append(name == null ? null : name.replace("'","''")).append("',");
        sBuilder.append(" `createTime` = '").append(createTime).append("',");
        sBuilder.append(" `ownerPid` = '").append(ownerPid).append("',");
        for (int i = 0; i < vicePidList.size(); ++i) {
            sBuilder.append(" `vicePidList_").append(i).append("` = '").append(vicePidList.get(i)).append("',");
        }
        sBuilder.append(" `totalRMB` = '").append(totalRMB).append("',");
        sBuilder.append(" `gameType` = '").append(gameType).append("',");
        sBuilder.append(" `state` = '").append(state).append("',");
        sBuilder.append(" `yDayPid` = '").append(yDayPid).append("',");
        sBuilder.append(" `yDayHuType` = '").append(yDayHuType).append("',");
        sBuilder.append(" `yDayPoint` = '").append(yDayPoint).append("',");
        sBuilder.append(" `yDayZhongMa` = '").append(yDayZhongMa).append("',");
        for (int i = 0; i < yDayShouCard.size(); ++i) {
            sBuilder.append(" `yDayShouCard_").append(i).append("` = '").append(yDayShouCard.get(i)).append("',");
        }
        sBuilder.append(" `yDayHuCard` = '").append(yDayHuCard).append("',");
        sBuilder.append(" `yDayPublicCardListString` = '").append(yDayPublicCardListString == null ? null : yDayPublicCardListString.replace("'","''")).append("',");
        sBuilder.append(" `pid` = '").append(pid).append("',");
        sBuilder.append(" `huType` = '").append(huType).append("',");
        sBuilder.append(" `point` = '").append(point).append("',");
        sBuilder.append(" `zhongMa` = '").append(zhongMa).append("',");
        for (int i = 0; i < shouCard.size(); ++i) {
            sBuilder.append(" `shouCard_").append(i).append("` = '").append(shouCard.get(i)).append("',");
        }
        sBuilder.append(" `huCard` = '").append(huCard).append("',");
        sBuilder.append(" `publicCardListString` = '").append(publicCardListString == null ? null : publicCardListString.replace("'","''")).append("',");
        
        sBuilder.append(" `huizhang_id` = '").append(huizhang_id).append("',");
        sBuilder.append(" `fencheng` = '").append(fencheng).append("',");
        sBuilder.append(" `shoukuanzhanghao` = '").append(shoukuanzhanghao).append("',");
        sBuilder.append(" `shoukuanren` = '").append(shoukuanren).append("',");
        sBuilder.append(" `beizhu` = '").append(beizhu).append("',");
        sBuilder.append(" `have_youxi` = '").append(have_youxi).append("',");
        sBuilder.append(" `onelevel_agents_id` = '").append(onelevel_agents_id).append("',");
        
        sBuilder.append(" `top_agents_id` = '").append(top_agents_id).append("',");

        
        sBuilder.append(" `min_tixian` = '").append(min_tixian).append("',");

        
        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
    }

    
    
    
    


    
    
    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `family` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`familyID` bigint(20) NOT NULL DEFAULT '0' COMMENT '工会ID',"
                + "`proxyID` int(11) NOT NULL DEFAULT '0' COMMENT '代理ID',"
                + "`sid` int(11) NOT NULL DEFAULT '0' COMMENT '服务器id',"
                + "`name` varchar(20) NOT NULL DEFAULT '' COMMENT '工会名',"
                + "`createTime` bigint(20) NOT NULL DEFAULT '0' COMMENT '创建时间毫秒',"
                + "`ownerPid` bigint(20) NOT NULL DEFAULT '0' COMMENT '会长ID',"
                + "`vicePidList_0` bigint(20) NOT NULL DEFAULT '0' COMMENT '副会长ID列表',"
                + "`vicePidList_1` bigint(20) NOT NULL DEFAULT '0' COMMENT '副会长ID列表',"
                + "`vicePidList_2` bigint(20) NOT NULL DEFAULT '0' COMMENT '副会长ID列表',"
                + "`vicePidList_3` bigint(20) NOT NULL DEFAULT '0' COMMENT '副会长ID列表',"
                + "`vicePidList_4` bigint(20) NOT NULL DEFAULT '0' COMMENT '副会长ID列表',"
                + "`vicePidList_5` bigint(20) NOT NULL DEFAULT '0' COMMENT '副会长ID列表',"
                + "`vicePidList_6` bigint(20) NOT NULL DEFAULT '0' COMMENT '副会长ID列表',"
                + "`vicePidList_7` bigint(20) NOT NULL DEFAULT '0' COMMENT '副会长ID列表',"
                + "`vicePidList_8` bigint(20) NOT NULL DEFAULT '0' COMMENT '副会长ID列表',"
                + "`vicePidList_9` bigint(20) NOT NULL DEFAULT '0' COMMENT '副会长ID列表',"
                + "`totalRMB` bigint(20) NOT NULL DEFAULT '0' COMMENT '累计充值',"
                + "`gameType` int(11) NOT NULL DEFAULT '0' COMMENT '游戏类型',"
                + "`state` int(11) NOT NULL DEFAULT '0' COMMENT '工会状态',"
                + "`yDayPid` bigint(20) NOT NULL DEFAULT '0' COMMENT '昨日最佳牌型玩家ID',"
                + "`yDayHuType` int(11) NOT NULL DEFAULT '0' COMMENT '昨日胡类型',"
                + "`yDayPoint` int(11) NOT NULL DEFAULT '0' COMMENT '昨日获得积分',"
                + "`yDayZhongMa` int(11) NOT NULL DEFAULT '0' COMMENT '昨日中码',"
                + "`yDayShouCard_0` int(11) NOT NULL DEFAULT '0' COMMENT '昨日手牌',"
                + "`yDayShouCard_1` int(11) NOT NULL DEFAULT '0' COMMENT '昨日手牌',"
                + "`yDayShouCard_2` int(11) NOT NULL DEFAULT '0' COMMENT '昨日手牌',"
                + "`yDayShouCard_3` int(11) NOT NULL DEFAULT '0' COMMENT '昨日手牌',"
                + "`yDayShouCard_4` int(11) NOT NULL DEFAULT '0' COMMENT '昨日手牌',"
                + "`yDayShouCard_5` int(11) NOT NULL DEFAULT '0' COMMENT '昨日手牌',"
                + "`yDayShouCard_6` int(11) NOT NULL DEFAULT '0' COMMENT '昨日手牌',"
                + "`yDayShouCard_7` int(11) NOT NULL DEFAULT '0' COMMENT '昨日手牌',"
                + "`yDayShouCard_8` int(11) NOT NULL DEFAULT '0' COMMENT '昨日手牌',"
                + "`yDayShouCard_9` int(11) NOT NULL DEFAULT '0' COMMENT '昨日手牌',"
                + "`yDayShouCard_10` int(11) NOT NULL DEFAULT '0' COMMENT '昨日手牌',"
                + "`yDayShouCard_11` int(11) NOT NULL DEFAULT '0' COMMENT '昨日手牌',"
                + "`yDayShouCard_12` int(11) NOT NULL DEFAULT '0' COMMENT '昨日手牌',"
                + "`yDayShouCard_13` int(11) NOT NULL DEFAULT '0' COMMENT '昨日手牌',"
                + "`yDayHuCard` int(11) NOT NULL DEFAULT '0' COMMENT '昨日胡的牌',"
                + "`yDayPublicCardListString` varchar(150) NOT NULL DEFAULT '' COMMENT '昨日publicCardList字符串形式',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '最佳牌型玩家ID',"
                + "`huType` int(11) NOT NULL DEFAULT '0' COMMENT '胡类型',"
                + "`point` int(11) NOT NULL DEFAULT '0' COMMENT '获得积分',"
                + "`zhongMa` int(11) NOT NULL DEFAULT '0' COMMENT '中码',"
                + "`shouCard_0` int(11) NOT NULL DEFAULT '0' COMMENT '手牌',"
                + "`shouCard_1` int(11) NOT NULL DEFAULT '0' COMMENT '手牌',"
                + "`shouCard_2` int(11) NOT NULL DEFAULT '0' COMMENT '手牌',"
                + "`shouCard_3` int(11) NOT NULL DEFAULT '0' COMMENT '手牌',"
                + "`shouCard_4` int(11) NOT NULL DEFAULT '0' COMMENT '手牌',"
                + "`shouCard_5` int(11) NOT NULL DEFAULT '0' COMMENT '手牌',"
                + "`shouCard_6` int(11) NOT NULL DEFAULT '0' COMMENT '手牌',"
                + "`shouCard_7` int(11) NOT NULL DEFAULT '0' COMMENT '手牌',"
                + "`shouCard_8` int(11) NOT NULL DEFAULT '0' COMMENT '手牌',"
                + "`shouCard_9` int(11) NOT NULL DEFAULT '0' COMMENT '手牌',"
                + "`shouCard_10` int(11) NOT NULL DEFAULT '0' COMMENT '手牌',"
                + "`shouCard_11` int(11) NOT NULL DEFAULT '0' COMMENT '手牌',"
                + "`shouCard_12` int(11) NOT NULL DEFAULT '0' COMMENT '手牌',"
                + "`shouCard_13` int(11) NOT NULL DEFAULT '0' COMMENT '手牌',"
                + "`huCard` int(11) NOT NULL DEFAULT '0' COMMENT '胡的牌',"
                + "`publicCardListString` varchar(150) NOT NULL DEFAULT '' COMMENT 'publicCardList字符串形式',"
                
                + "`huizhang_id` int(11) NOT NULL DEFAULT '0' COMMENT '会长ID',"
                + "`fencheng` int(11) NOT NULL DEFAULT '0' COMMENT '分成',"
                + "`shoukuanzhanghao` varchar(255) NOT NULL DEFAULT '' COMMENT '收款账号',"
                + "`shoukuanren` varchar(255) NOT NULL DEFAULT '' COMMENT '收款人',"
                + "`beizhu` varchar(255) NOT NULL DEFAULT '' COMMENT '备注',"
                + "`have_youxi` varchar(255) NOT NULL DEFAULT '' COMMENT '游戏表',"
                + "`onelevel_agents_id` int(11) NOT NULL DEFAULT '0' COMMENT '一级代理',"
                + "`top_agents_id` int(11) NOT NULL DEFAULT '0' COMMENT '顶级代理',"
                + "`min_tixian` int(11) NOT NULL DEFAULT '0' COMMENT '最小提现',"

                
                + "UNIQUE INDEX `name` (`name`),"
                + "UNIQUE INDEX `familyID` (`familyID`),"
                + "PRIMARY KEY (`id`)"
                + ") COMMENT='工会'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=1";
        return sql;
    }


    public static void main(String[] args) {
        System.out.println(getSql_TableCreate());
    }
}
