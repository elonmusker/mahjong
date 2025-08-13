package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2106_DissolveRoomAgree extends BaseSendMsg {
    
    public long roomID;


    public static C2106_DissolveRoomAgree make(long roomID) {
        C2106_DissolveRoomAgree ret = new C2106_DissolveRoomAgree();
        ret.roomID = roomID;

        return ret;
    

    }
}