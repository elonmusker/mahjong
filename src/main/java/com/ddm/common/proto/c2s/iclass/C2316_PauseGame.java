package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2316_PauseGame extends BaseSendMsg {
    
    public long roomID;


    public static C2316_PauseGame make(long roomID) {
        C2316_PauseGame ret = new C2316_PauseGame();
        ret.roomID = roomID;

        return ret;
    

    }
}