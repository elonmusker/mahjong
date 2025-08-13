package com.ddm.common.proto.c2s.iclass.ndmj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.MJRoomEndResult;

public class SNDMJ_RoomEnd<T> extends BaseSendMsg {
    
    public T record;
    public MJRoomEndResult sRoomEndResult;

    public static <T>SNDMJ_RoomEnd make(T record,MJRoomEndResult sRoomEndResult) {
    	SNDMJ_RoomEnd ret = new SNDMJ_RoomEnd();
        ret.record = record;
        ret.sRoomEndResult = sRoomEndResult;
        return ret;
    

    }
}