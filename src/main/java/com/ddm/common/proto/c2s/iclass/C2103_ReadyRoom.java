package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2103_ReadyRoom extends BaseSendMsg {
    
    public long roomID;
    public int posIndex;


    public static C2103_ReadyRoom make(long roomID, int posIndex) {
        C2103_ReadyRoom ret = new C2103_ReadyRoom();
        ret.roomID = roomID;
        ret.posIndex = posIndex;

        return ret;
    

    }
}