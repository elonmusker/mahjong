package com.ddm.common.proto.c2s.iclass.pt13mj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SPT13MJ_SetEnd<T> extends BaseSendMsg {
    
    public long roomID;
    public T setEnd;


    public static <T>SPT13MJ_SetEnd make(long roomID, T setEnd) {
    	SPT13MJ_SetEnd ret = new SPT13MJ_SetEnd();
        ret.roomID = roomID;
        ret.setEnd = setEnd;

        return ret;
    

    }
}