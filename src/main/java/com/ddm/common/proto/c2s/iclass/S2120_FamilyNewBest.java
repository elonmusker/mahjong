package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;

public class S2120_FamilyNewBest extends BaseSendMsg {
    
    public long familyID;
    public long yDayPid;
    public String yDayPidName;
    public String yDayHeadImageUrl;
    public int yDayHuType;
    public int yDayPoint;
    public int yDayZhongMa;
    public List<Integer> yDayShouCard;
    public int yDayHuCard;
    public String yDayPublicCardListString;


    public static S2120_FamilyNewBest make(long familyID, long yDayPid, String yDayPidName, String yDayHeadImageUrl, int yDayHuType, int yDayPoint, int yDayZhongMa, List<Integer> yDayShouCard, int yDayHuCard, String yDayPublicCardListString) {
        S2120_FamilyNewBest ret = new S2120_FamilyNewBest();
        ret.familyID = familyID;
        ret.yDayPid = yDayPid;
        ret.yDayPidName = yDayPidName;
        ret.yDayHeadImageUrl = yDayHeadImageUrl;
        ret.yDayHuType = yDayHuType;
        ret.yDayPoint = yDayPoint;
        ret.yDayZhongMa = yDayZhongMa;
        ret.yDayShouCard = yDayShouCard;
        ret.yDayHuCard = yDayHuCard;
        ret.yDayPublicCardListString = yDayPublicCardListString;

        return ret;
    

    }
}