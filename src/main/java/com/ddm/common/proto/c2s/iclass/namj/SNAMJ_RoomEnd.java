package com.ddm.common.proto.c2s.iclass.namj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.MJRoomEndResult;

public class SNAMJ_RoomEnd<T> extends BaseSendMsg {
    
    public T record;
    public MJRoomEndResult sRoomEndResult;

    public static <T>SNAMJ_RoomEnd make(T record,MJRoomEndResult sRoomEndResult) {
    	SNAMJ_RoomEnd ret = new SNAMJ_RoomEnd();
        ret.record = record;
        ret.sRoomEndResult = sRoomEndResult;
        return ret;
    

    }
}