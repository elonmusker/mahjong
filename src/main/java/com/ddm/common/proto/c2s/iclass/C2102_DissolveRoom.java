package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2102_DissolveRoom extends BaseSendMsg {
    
    public long roomID;


    public static C2102_DissolveRoom make(long roomID) {
        C2102_DissolveRoom ret = new C2102_DissolveRoom();
        ret.roomID = roomID;

        return ret;
    

    }
}