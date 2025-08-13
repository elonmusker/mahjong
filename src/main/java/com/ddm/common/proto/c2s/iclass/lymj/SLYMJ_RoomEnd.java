package com.ddm.common.proto.c2s.iclass.lymj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.MJRoomEndResult;
import com.ddm.common.proto.c2s.cclass.lymj.LYMJRoom_Record;

public class SLYMJ_RoomEnd extends BaseSendMsg {
    
    public LYMJRoom_Record record;
    public MJRoomEndResult sRoomEndResult;

    public static SLYMJ_RoomEnd make(LYMJRoom_Record record,MJRoomEndResult sRoomEndResult) {
    	SLYMJ_RoomEnd ret = new SLYMJ_RoomEnd();
        ret.record = record;
        ret.sRoomEndResult = sRoomEndResult;
        return ret;
    

    }
}