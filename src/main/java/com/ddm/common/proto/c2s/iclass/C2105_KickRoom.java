package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2105_KickRoom extends BaseSendMsg {
    
    public long roomID;
    public int posIndex;


    public static C2105_KickRoom make(long roomID, int posIndex) {
        C2105_KickRoom ret = new C2105_KickRoom();
        ret.roomID = roomID;
        ret.posIndex = posIndex;

        return ret;
    

    }
}