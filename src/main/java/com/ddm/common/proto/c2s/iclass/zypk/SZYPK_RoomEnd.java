package com.ddm.common.proto.c2s.iclass.zypk;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPKRoom_Record;


public class SZYPK_RoomEnd extends BaseSendMsg {
    
    public ZYPKRoom_Record record;

    public static SZYPK_RoomEnd make(ZYPKRoom_Record record) {
        SZYPK_RoomEnd ret = new SZYPK_RoomEnd();
        ret.record = record;
        return ret;
    

    }
}