package com.ddm.common.proto.c2s.iclass.zzmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.MJRoomEndResult;

public class SZZMJ_RoomEnd<T> extends BaseSendMsg {
    
    public T record;
    public MJRoomEndResult sRoomEndResult;

    public static <T>SZZMJ_RoomEnd make(T record,MJRoomEndResult sRoomEndResult) {
    	SZZMJ_RoomEnd ret = new SZZMJ_RoomEnd();
        ret.record = record;
        ret.sRoomEndResult = sRoomEndResult;
        return ret;
    

    }
}