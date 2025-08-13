package com.ddm.common.proto.c2s.iclass.lymj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class CLYMJ_SQOpCard extends BaseSendMsg {
    
    public long roomID;
    public int opType;


    public static CLYMJ_SQOpCard make(long roomID, int opType) {
    	CLYMJ_SQOpCard ret = new CLYMJ_SQOpCard();
        ret.roomID = roomID;
        ret.opType = opType;

        return ret;
    

    }
}