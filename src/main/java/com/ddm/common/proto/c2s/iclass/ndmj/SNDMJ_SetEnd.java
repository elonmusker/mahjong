package com.ddm.common.proto.c2s.iclass.ndmj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SNDMJ_SetEnd<T> extends BaseSendMsg {
    
    public long roomID;
    public T setEnd;


    public static <T>SNDMJ_SetEnd make(long roomID, T setEnd) {
    	SNDMJ_SetEnd ret = new SNDMJ_SetEnd();
        ret.roomID = roomID;
        ret.setEnd = setEnd;

        return ret;
    

    }
}