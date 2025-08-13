package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2227_InitRankInfo extends BaseSendMsg {
    
    public int rankType;


    public static C2227_InitRankInfo make(int rankType) {
        C2227_InitRankInfo ret = new C2227_InitRankInfo();
        ret.rankType = rankType;

        return ret;
    

    }
}