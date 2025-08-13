package com.ddm.common.proto.c2s.iclass.zjjhmj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;


public class SZJJHMJ_SetEnd<T> extends BaseSendMsg {
    
    public long roomID;
    public T setEnd;


    public static <T>SZJJHMJ_SetEnd make(long roomID, T setEnd) {
    	SZJJHMJ_SetEnd ret = new SZJJHMJ_SetEnd();
        ret.roomID = roomID;
        ret.setEnd = setEnd;

        return ret;
    

    }
}