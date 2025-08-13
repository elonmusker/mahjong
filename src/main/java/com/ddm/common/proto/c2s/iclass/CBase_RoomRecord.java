package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class CBase_RoomRecord extends BaseSendMsg {
    public long roomID;


    public static CBase_RoomRecord make(long roomID) {
    	CBase_RoomRecord ret = new CBase_RoomRecord();
    	ret.roomID = roomID;

        return ret;
    

    }
}