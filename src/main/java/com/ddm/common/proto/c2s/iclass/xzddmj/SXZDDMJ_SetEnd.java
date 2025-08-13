package com.ddm.common.proto.c2s.iclass.xzddmj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;


public class SXZDDMJ_SetEnd<T> extends BaseSendMsg {
    
    public long roomID;
    public T setEnd;


    public static <T>SXZDDMJ_SetEnd make(long roomID, T setEnd) {
    	SXZDDMJ_SetEnd ret = new SXZDDMJ_SetEnd();
        ret.roomID = roomID;
        ret.setEnd = setEnd;

        return ret;
    

    }
}