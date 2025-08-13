package com.ddm.common.proto.c2s.iclass.lymj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class CLYMJ_StartGame extends BaseSendMsg {
    
    public long roomID;


    public static CLYMJ_StartGame make(long roomID) {
    	CLYMJ_StartGame ret = new CLYMJ_StartGame();
        ret.roomID = roomID;

        return ret;
    

    }
}