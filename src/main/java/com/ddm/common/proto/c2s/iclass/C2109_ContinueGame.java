package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2109_ContinueGame extends BaseSendMsg {
    
    public long roomID;


    public static C2109_ContinueGame make(long roomID) {
        C2109_ContinueGame ret = new C2109_ContinueGame();
        ret.roomID = roomID;

        return ret;
    

    }
}