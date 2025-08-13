package com.ddm.common.proto.c2s.iclass.namj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SNAMJ_SetEnd<T> extends BaseSendMsg {
    
    public long roomID;
    public T setEnd;


    public static <T>SNAMJ_SetEnd make(long roomID, T setEnd) {
    	SNAMJ_SetEnd ret = new SNAMJ_SetEnd();
        ret.roomID = roomID;
        ret.setEnd = setEnd;

        return ret;
    

    }
}