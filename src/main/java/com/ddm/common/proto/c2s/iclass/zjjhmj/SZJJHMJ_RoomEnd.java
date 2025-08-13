package com.ddm.common.proto.c2s.iclass.zjjhmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.MJRoomEndResult;


public class SZJJHMJ_RoomEnd<T> extends BaseSendMsg {
    
    public T record;
    public MJRoomEndResult sRoomEndResult;

    public static <T>SZJJHMJ_RoomEnd make(T record, MJRoomEndResult sRoomEndResult) {
    	SZJJHMJ_RoomEnd ret = new SZJJHMJ_RoomEnd();
        ret.record = record;
        ret.sRoomEndResult = sRoomEndResult;
        return ret;
    

    }
}