package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2343_ContinueRoom extends BaseSendMsg {
    
    public long roomID;


    public static C2343_ContinueRoom make(long roomID) {
        C2343_ContinueRoom ret = new C2343_ContinueRoom();
        ret.roomID = roomID;

        return ret;
    

    }
}