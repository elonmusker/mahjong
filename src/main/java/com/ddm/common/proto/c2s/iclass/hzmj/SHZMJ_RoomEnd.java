package com.ddm.common.proto.c2s.iclass.hzmj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.MJRoomEndResult;

public class SHZMJ_RoomEnd<T> extends BaseSendMsg {
    
    public T record;
    public MJRoomEndResult sRoomEndResult;

    public static <T>SHZMJ_RoomEnd make(T record,MJRoomEndResult sRoomEndResult) {
    	SHZMJ_RoomEnd ret = new SHZMJ_RoomEnd();
        ret.record = record;
        ret.sRoomEndResult = sRoomEndResult;
        return ret;
    

    }
}