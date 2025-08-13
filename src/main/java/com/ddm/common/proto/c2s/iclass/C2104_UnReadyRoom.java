package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2104_UnReadyRoom extends BaseSendMsg {
    
    public long roomID;
    public int posIndex;


    public static C2104_UnReadyRoom make(long roomID, int posIndex) {
        C2104_UnReadyRoom ret = new C2104_UnReadyRoom();
        ret.roomID = roomID;
        ret.posIndex = posIndex;

        return ret;
    

    }
}