package com.ddm.common.proto.c2s.iclass.sss;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class SSSS_PosLeave extends BaseSendMsg {
    
    public long roomID;
    public int pos;
    public boolean beKick;


    public static SSSS_PosLeave make(long roomID, int pos, boolean beKick) {
        SSSS_PosLeave ret = new SSSS_PosLeave();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.beKick = beKick;

        return ret;
    

    }
}