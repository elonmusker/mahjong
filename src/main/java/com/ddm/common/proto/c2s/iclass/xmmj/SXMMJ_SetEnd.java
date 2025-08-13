package com.ddm.common.proto.c2s.iclass.xmmj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class SXMMJ_SetEnd<T> extends BaseSendMsg {
    
    public long roomID;
    public T setEnd;


    public static <T>SXMMJ_SetEnd make(long roomID, T setEnd) {
    	SXMMJ_SetEnd ret = new SXMMJ_SetEnd();
        ret.roomID = roomID;
        ret.setEnd = setEnd;

        return ret;
    

    }
}