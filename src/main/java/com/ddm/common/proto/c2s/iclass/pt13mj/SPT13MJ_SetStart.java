package com.ddm.common.proto.c2s.iclass.pt13mj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SPT13MJ_SetStart<T> extends BaseSendMsg {
    
    public long roomID;
    public T setInfo;


    public static <T>SPT13MJ_SetStart make(long roomID, T setInfo) {
    	SPT13MJ_SetStart ret = new SPT13MJ_SetStart();
        ret.roomID = roomID;
        ret.setInfo = setInfo;
        //打印数组看看
       
        return ret;
    }
}