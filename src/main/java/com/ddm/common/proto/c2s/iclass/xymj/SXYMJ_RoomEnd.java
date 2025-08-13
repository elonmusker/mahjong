package com.ddm.common.proto.c2s.iclass.xymj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.MJRoomEndResult;

public class SXYMJ_RoomEnd<T> extends BaseSendMsg {
    
    public T record;
    public MJRoomEndResult sRoomEndResult;

    public static <T>SXYMJ_RoomEnd make(T record,MJRoomEndResult sRoomEndResult) {
    	SXYMJ_RoomEnd ret = new SXYMJ_RoomEnd();
        ret.record = record;
        ret.sRoomEndResult = sRoomEndResult;
        return ret;
    

    }
}