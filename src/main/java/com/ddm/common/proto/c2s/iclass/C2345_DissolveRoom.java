package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2345_DissolveRoom extends BaseSendMsg {
    
    public long roomID;
    public boolean isImmedia;


    public static C2345_DissolveRoom make(long roomID, boolean isImmedia) {
        C2345_DissolveRoom ret = new C2345_DissolveRoom();
        ret.roomID = roomID;
        ret.isImmedia = isImmedia;

        return ret;
    

    }
}