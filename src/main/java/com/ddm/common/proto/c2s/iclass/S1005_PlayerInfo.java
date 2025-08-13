package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class S1005_PlayerInfo extends BaseSendMsg {
    
    public long pid;
    public long accountID;
    public String name;
    public int icon;
    public int sex;
    public String headImageUrl;
    public long createTime;
    public int lv;
    public int gmLevel;
    public int vipLv;
    public int vipExp;
    public int totalRecharge;
    public int crystal;
    public int gold;
    public int roomCard;
    public int fastCard;

    public String realName;
    public String realNumber;
    
    public int currentGameType;
    public static S1005_PlayerInfo make(long pid, long accountID, String name, int icon, int sex, String headImageUrl, long createTime, int lv, int gmLevel, int vipLv, int vipExp, int totalRecharge, int crystal, int gold, int roomCard, int fastCard,String realName,String realNumber,int currentGameType) {
        S1005_PlayerInfo ret = new S1005_PlayerInfo();
        ret.pid = pid;
        ret.accountID = accountID;
        ret.name = name;
        ret.icon = icon;
        ret.sex = sex;
        ret.headImageUrl = headImageUrl;
        ret.createTime = createTime;
        ret.lv = lv;
        ret.gmLevel = gmLevel;
        ret.vipLv = vipLv;
        ret.vipExp = vipExp;
        ret.totalRecharge = totalRecharge;
        ret.crystal = crystal;
        ret.gold = gold;
        ret.roomCard = roomCard;
        ret.fastCard = fastCard;
        ret.realName = realName;
        ret.realNumber = realNumber;
        ret.currentGameType = currentGameType;
        return ret;
    

    }
}