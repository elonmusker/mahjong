package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2113_RoomRecord extends BaseSendMsg {
    
    public long roomID;


    public static C2113_RoomRecord make(long roomID) {
        C2113_RoomRecord ret = new C2113_RoomRecord();
        ret.roomID = roomID;

        return ret;
    

    }
}