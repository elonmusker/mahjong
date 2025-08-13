package com.ddm.common.proto.c2s.iclass.sss;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class CSSS_Reward extends BaseSendMsg {
    
    public long roomID;


    public static CSSS_Reward make(long roomID) {
        CSSS_Reward ret = new CSSS_Reward();
        ret.roomID = roomID;

        return ret;
    

    }
}