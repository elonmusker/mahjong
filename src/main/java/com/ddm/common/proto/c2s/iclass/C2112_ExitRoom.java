package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2112_ExitRoom extends BaseSendMsg {
    
    public long roomID;
    public int posIndex;


    public static C2112_ExitRoom make(long roomID, int posIndex) {
        C2112_ExitRoom ret = new C2112_ExitRoom();
        ret.roomID = roomID;
        ret.posIndex = posIndex;

        return ret;
    

    }
}