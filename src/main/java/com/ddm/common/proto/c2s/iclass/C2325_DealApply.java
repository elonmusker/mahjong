package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2325_DealApply extends BaseSendMsg {
    
    public long roomID;
    public long applyID;
    public boolean isAgree;


    public static C2325_DealApply make(long roomID, long applyID, boolean isAgree) {
        C2325_DealApply ret = new C2325_DealApply();
        ret.roomID = roomID;
        ret.applyID = applyID;
        ret.isAgree = isAgree;

        return ret;
    

    }
}