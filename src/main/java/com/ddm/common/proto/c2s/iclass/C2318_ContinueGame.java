package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2318_ContinueGame extends BaseSendMsg {
    
    public long roomID;


    public static C2318_ContinueGame make(long roomID) {
        C2318_ContinueGame ret = new C2318_ContinueGame();
        ret.roomID = roomID;

        return ret;
    

    }
}