package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class S2218_Dissolve extends BaseSendMsg {
    
    public long roomID;
    public boolean ownnerForce;


    public static S2218_Dissolve make(long roomID, boolean ownnerForce) {
        S2218_Dissolve ret = new S2218_Dissolve();
        ret.roomID = roomID;
        ret.ownnerForce = ownnerForce;

        return ret;
    

    }
}