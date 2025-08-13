package com.ddm.common.proto.c2s.iclass.ygmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.MJRoomEndResult;


public class SYGMJ_RoomEnd<T> extends BaseSendMsg {
    
    public T record;
    public MJRoomEndResult sRoomEndResult;

    public static <T>SYGMJ_RoomEnd make(T record,MJRoomEndResult sRoomEndResult) {
    	SYGMJ_RoomEnd ret = new SYGMJ_RoomEnd();
        ret.record = record;
        ret.sRoomEndResult = sRoomEndResult;
        return ret;
    

    }
}