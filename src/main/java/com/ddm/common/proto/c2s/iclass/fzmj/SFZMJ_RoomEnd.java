package com.ddm.common.proto.c2s.iclass.fzmj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.MJRoomEndResult;

public class SFZMJ_RoomEnd<T> extends BaseSendMsg {
    
    public T record;
    public MJRoomEndResult sRoomEndResult;

    public static <T>SFZMJ_RoomEnd make(T record,MJRoomEndResult sRoomEndResult) {
    	SFZMJ_RoomEnd ret = new SFZMJ_RoomEnd();
        ret.record = record;
        ret.sRoomEndResult = sRoomEndResult;
        return ret;
    

    }
}