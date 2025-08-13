package com.ddm.common.proto.c2s.iclass.hzmj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SHZMJ_SetEnd<T> extends BaseSendMsg {
    
    public long roomID;
    public T setEnd;


    public static <T>SHZMJ_SetEnd make(long roomID, T setEnd) {
    	SHZMJ_SetEnd ret = new SHZMJ_SetEnd();
        ret.roomID = roomID;
        ret.setEnd = setEnd;

        return ret;
    

    }
}