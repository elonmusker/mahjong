package com.ddm.common.proto.c2s.iclass.sss;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SSSS_Dissolve extends BaseSendMsg {
    
    public long roomID;
    public boolean ownnerForce;


    public static SSSS_Dissolve make(long roomID, boolean ownnerForce) {
    	SSSS_Dissolve ret = new SSSS_Dissolve();
        ret.roomID = roomID;
        ret.ownnerForce = ownnerForce;

        return ret;
    

    }
}
