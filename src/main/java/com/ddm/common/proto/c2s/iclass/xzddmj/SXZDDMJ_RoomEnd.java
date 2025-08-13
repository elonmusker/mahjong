package com.ddm.common.proto.c2s.iclass.xzddmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.MJRoomEndResult;


public class SXZDDMJ_RoomEnd<T> extends BaseSendMsg {
    
    public T record;
    public MJRoomEndResult sRoomEndResult;

    public static <T>SXZDDMJ_RoomEnd make(T record,MJRoomEndResult sRoomEndResult) {
    	SXZDDMJ_RoomEnd ret = new SXZDDMJ_RoomEnd();
        ret.record = record;
        ret.sRoomEndResult = sRoomEndResult;
        return ret;
    

    }
}