package com.ddm.common.proto.c2s.iclass.xymj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;


public class SXYMJ_SetEnd<T> extends BaseSendMsg {
    
    public long roomID;
    public T setEnd;


    public static <T>SXYMJ_SetEnd make(long roomID, T setEnd) {
    	SXYMJ_SetEnd ret = new SXYMJ_SetEnd();
        ret.roomID = roomID;
        ret.setEnd = setEnd;

        return ret;
    

    }
}