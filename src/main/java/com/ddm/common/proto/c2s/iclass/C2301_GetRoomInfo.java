package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2301_GetRoomInfo extends BaseSendMsg {
    
    public long roomID;


    public static C2301_GetRoomInfo make(long roomID) {
        C2301_GetRoomInfo ret = new C2301_GetRoomInfo();
        ret.roomID = roomID;

        return ret;
    

    }
}