package com.ddm.common.proto.c2s.iclass.qzmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.MJRoomEndResult;

public class SQZMJ_RoomEnd<T> extends BaseSendMsg {
    
    public T record;
    public MJRoomEndResult sRoomEndResult;

    public static <T>SQZMJ_RoomEnd make(T record,MJRoomEndResult sRoomEndResult) {
    	SQZMJ_RoomEnd ret = new SQZMJ_RoomEnd();
        ret.record = record;
        ret.sRoomEndResult = sRoomEndResult;
        return ret;
    

    }
}