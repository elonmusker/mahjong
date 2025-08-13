package com.ddm.common.proto.c2s.iclass.ygmj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;


public class SYGMJ_SetEnd<T> extends BaseSendMsg {
    
    public long roomID;
    public T setEnd;


    public static <T>SYGMJ_SetEnd make(long roomID, T setEnd) {
    	SYGMJ_SetEnd ret = new SYGMJ_SetEnd();
        ret.roomID = roomID;
        ret.setEnd = setEnd;

        return ret;
    

    }
}