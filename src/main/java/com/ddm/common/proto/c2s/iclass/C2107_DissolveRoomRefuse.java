package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2107_DissolveRoomRefuse extends BaseSendMsg {
    
    public long roomID;


    public static C2107_DissolveRoomRefuse make(long roomID) {
        C2107_DissolveRoomRefuse ret = new C2107_DissolveRoomRefuse();
        ret.roomID = roomID;

        return ret;
    

    }
}