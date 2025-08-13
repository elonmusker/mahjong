package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.SFamilyYesterday;

import java.util.List;

public class S2117_InitFamily extends BaseSendMsg {
    
    public long familyID;
    public long createTime;
    public String name;
    public long ownerPid;
    public List<Long> vicePidList;
    public List<SFamilyYesterday> sYesterday;
//    public long yDayPid;
//    public String yDayPidName;
//    public String yDayHeadImageUrl;
//    public int yDayHuType;
//    public int yDayPoint;
//    public int yDayZhongMa;
//    public List<Integer> yDayShouCard;
//    public int yDayHuCard;
//    public String yDayPublicCardListString;


    public static S2117_InitFamily make(long familyID, long createTime, String name, long ownerPid, List<Long> vicePidList, List<SFamilyYesterday> sYesterday) {
        S2117_InitFamily ret = new S2117_InitFamily();
        ret.familyID = familyID;
        ret.createTime = createTime;
        ret.name = name;
        ret.ownerPid = ownerPid;
        ret.vicePidList = vicePidList;
        ret.sYesterday = sYesterday;
//        ret.yDayPid = yDayPid;
//        ret.yDayPidName = yDayPidName;
//        ret.yDayHeadImageUrl = yDayHeadImageUrl;
//        ret.yDayHuType = yDayHuType;
//        ret.yDayPoint = yDayPoint;
//        ret.yDayZhongMa = yDayZhongMa;
//        ret.yDayShouCard = yDayShouCard;
//        ret.yDayHuCard = yDayHuCard;
//        ret.yDayPublicCardListString = yDayPublicCardListString;

        return ret;
    

    }
}