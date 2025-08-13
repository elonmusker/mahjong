package com.ddm.common.proto.c2s.iclass.fzmj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SFZMJ_SetEnd<T> extends BaseSendMsg {
    
    public long roomID;
    public T setEnd;


    public static <T>SFZMJ_SetEnd make(long roomID, T setEnd) {
    	SFZMJ_SetEnd ret = new SFZMJ_SetEnd();
        ret.roomID = roomID;
        ret.setEnd = setEnd;

        return ret;
    

    }
}