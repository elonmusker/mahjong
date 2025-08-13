package com.ddm.common.proto.c2s.iclass.sss;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;


public class SSSS_ResultTest extends BaseSendMsg {
    public long roomID;

    
    public static SSSS_ResultTest make(long roomID) {
    	SSSS_ResultTest ret = new SSSS_ResultTest();
        ret.roomID = roomID;
     
        return ret;
    }
}
