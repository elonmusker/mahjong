package com.ddm.common.proto.c2s.iclass.pt13mj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.MJRoomEndResult;

public class SPT13MJ_RoomEnd<T> extends BaseSendMsg {
    
    public T record;
    public MJRoomEndResult sRoomEndResult;

    public static <T>SPT13MJ_RoomEnd make(T record,MJRoomEndResult sRoomEndResult) {
    	SPT13MJ_RoomEnd ret = new SPT13MJ_RoomEnd();
        ret.record = record;
        ret.sRoomEndResult = sRoomEndResult;
        return ret;
    

    }
}