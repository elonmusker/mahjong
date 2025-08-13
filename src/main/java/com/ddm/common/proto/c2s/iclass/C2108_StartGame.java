package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2108_StartGame extends BaseSendMsg {
    
    public long roomID;


    public static C2108_StartGame make(long roomID) {
        C2108_StartGame ret = new C2108_StartGame();
        ret.roomID = roomID;

        return ret;
    

    }
}