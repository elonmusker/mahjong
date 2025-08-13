package com.ddm.common.proto.c2s.iclass.zzmj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;


public class SZZMJ_SetEnd<T> extends BaseSendMsg {
    
    public long roomID;
    public T setEnd;


    public static <T>SZZMJ_SetEnd make(long roomID, T setEnd) {
    	SZZMJ_SetEnd ret = new SZZMJ_SetEnd();
        ret.roomID = roomID;
        ret.setEnd = setEnd;

        return ret;
    

    }
}