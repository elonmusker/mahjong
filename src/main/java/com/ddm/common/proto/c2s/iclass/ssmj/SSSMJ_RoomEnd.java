package com.ddm.common.proto.c2s.iclass.ssmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.MJRoomEndResult;

public class SSSMJ_RoomEnd<T> extends BaseSendMsg {
    
    public T record;
    public MJRoomEndResult sRoomEndResult;

    public static <T>SSSMJ_RoomEnd make(T record,MJRoomEndResult sRoomEndResult) {
    	SSSMJ_RoomEnd ret = new SSSMJ_RoomEnd();
        ret.record = record;
        ret.sRoomEndResult = sRoomEndResult;
        return ret;
    

    }
}