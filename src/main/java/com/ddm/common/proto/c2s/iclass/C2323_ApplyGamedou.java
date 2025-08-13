package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2323_ApplyGamedou extends BaseSendMsg {
    
    public long roomID;
    public int douCnt;


    public static C2323_ApplyGamedou make(long roomID, int douCnt) {
        C2323_ApplyGamedou ret = new C2323_ApplyGamedou();
        ret.roomID = roomID;
        ret.douCnt = douCnt;

        return ret;
    

    }
}