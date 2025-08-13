package com.ddm.common.proto.c2s.iclass.xmmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class CXMMJ_SQOpCard extends BaseSendMsg {
    
    public long roomID;
    public int opType;


    public static CXMMJ_SQOpCard make(long roomID, int opType) {
    	CXMMJ_SQOpCard ret = new CXMMJ_SQOpCard();
        ret.roomID = roomID;
        ret.opType = opType;

        return ret;
    

    }
}