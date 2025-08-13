package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2100_GetRoomInfo extends BaseSendMsg {
    
    public long roomID;


    public static C2100_GetRoomInfo make(long roomID) {
        C2100_GetRoomInfo ret = new C2100_GetRoomInfo();
        ret.roomID = roomID;

        return ret;
    

    }
}