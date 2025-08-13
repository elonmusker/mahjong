package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2311_StartRoom extends BaseSendMsg {
    
    public long roomID;


    public static C2311_StartRoom make(long roomID) {
        C2311_StartRoom ret = new C2311_StartRoom();
        ret.roomID = roomID;

        return ret;
    

    }
}