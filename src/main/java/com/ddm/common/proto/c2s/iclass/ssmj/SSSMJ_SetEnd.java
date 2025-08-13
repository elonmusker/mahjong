package com.ddm.common.proto.c2s.iclass.ssmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class SSSMJ_SetEnd<T> extends BaseSendMsg {
    
    public long roomID;
    public T setEnd;


    public static <T>SSSMJ_SetEnd make(long roomID, T setEnd) {
    	SSSMJ_SetEnd ret = new SSSMJ_SetEnd();
        ret.roomID = roomID;
        ret.setEnd = setEnd;

        return ret;
    

    }
}