package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2305_ExitRoom extends BaseSendMsg {
    
    public long roomID;


    public static C2305_ExitRoom make(long roomID) {
        C2305_ExitRoom ret = new C2305_ExitRoom();
        ret.roomID = roomID;

        return ret;
    

    }
}