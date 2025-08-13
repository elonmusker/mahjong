package com.ddm.common.proto.c2s.iclass.xmmj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.MJRoomEndResult;

public class SXMMJ_RoomEnd<T> extends BaseSendMsg {
    
    public T record;
    public MJRoomEndResult sRoomEndResult;

    public static <T>SXMMJ_RoomEnd make(T record,MJRoomEndResult sRoomEndResult) {
    	SXMMJ_RoomEnd ret = new SXMMJ_RoomEnd();
        ret.record = record;
        ret.sRoomEndResult = sRoomEndResult;
        return ret;
    

    }
}