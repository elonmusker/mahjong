package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2320_KickRoom extends BaseSendMsg {
    
    public long roomID;
    public long pid;


    public static C2320_KickRoom make(long roomID, long pid) {
        C2320_KickRoom ret = new C2320_KickRoom();
        ret.roomID = roomID;
        ret.pid = pid;

        return ret;
    

    }
}