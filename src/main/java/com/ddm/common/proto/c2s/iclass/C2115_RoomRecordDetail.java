package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2115_RoomRecordDetail extends BaseSendMsg {
    
    public long roomID;


    public static C2115_RoomRecordDetail make(long roomID) {
        C2115_RoomRecordDetail ret = new C2115_RoomRecordDetail();
        ret.roomID = roomID;

        return ret;
    

    }
}