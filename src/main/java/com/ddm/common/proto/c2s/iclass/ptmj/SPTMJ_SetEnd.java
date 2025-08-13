package com.ddm.common.proto.c2s.iclass.ptmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class SPTMJ_SetEnd<T> extends BaseSendMsg {
    
    public long roomID;
    public T setEnd;


    public static <T>SPTMJ_SetEnd make(long roomID, T setEnd) {
    	SPTMJ_SetEnd ret = new SPTMJ_SetEnd();
        ret.roomID = roomID;
        ret.setEnd = setEnd;

        return ret;
    

    }
}