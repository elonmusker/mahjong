package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class S2212_PosLeave extends BaseSendMsg {
    
    public long roomID;
    public int pos;
    public boolean beKick;


    public static S2212_PosLeave make(long roomID, int pos, boolean beKick) {
        S2212_PosLeave ret = new S2212_PosLeave();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.beKick = beKick;

        return ret;
    

    }
}