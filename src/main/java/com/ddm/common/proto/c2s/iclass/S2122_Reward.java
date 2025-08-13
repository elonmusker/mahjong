package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class S2122_Reward extends BaseSendMsg {
    
    public long roomID;
    public long rpid;


    public static S2122_Reward make(long roomID, long rpid) {
        S2122_Reward ret = new S2122_Reward();
        ret.roomID = roomID;
        ret.rpid = rpid;

        return ret;
    

    }
}