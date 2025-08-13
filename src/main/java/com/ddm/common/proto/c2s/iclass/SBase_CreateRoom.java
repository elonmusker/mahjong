package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;


public class SBase_CreateRoom extends BaseSendMsg {
    
    public long roomID;
    public String roomKey;
    public int createType;
    public static SBase_CreateRoom make(long roomID, String roomKey,int createType) {
    	SBase_CreateRoom ret = new SBase_CreateRoom();
        ret.roomID = roomID;
        ret.roomKey = roomKey;
        ret.createType = createType;
        return ret;
    }
}