package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.RankPlayerInfo;

import java.util.List;

public class S2227_InitRankInfo extends BaseSendMsg {
    
    public int rankType;
    public List<RankPlayerInfo> rankPlayerInfoList;


    public static S2227_InitRankInfo make(int rankType, List<RankPlayerInfo> rankPlayerInfoList) {
        S2227_InitRankInfo ret = new S2227_InitRankInfo();
        ret.rankType = rankType;
        ret.rankPlayerInfoList = rankPlayerInfoList;

        return ret;
    

    }
}