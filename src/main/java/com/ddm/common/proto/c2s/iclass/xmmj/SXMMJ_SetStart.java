package com.ddm.common.proto.c2s.iclass.xmmj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class SXMMJ_SetStart<T> extends BaseSendMsg {
    
    public long roomID;
    public T setInfo;


    public static <T>SXMMJ_SetStart make(long roomID, T setInfo) {
    	SXMMJ_SetStart ret = new SXMMJ_SetStart();
        ret.roomID = roomID;
        ret.setInfo = setInfo;
        //打印数组看看
       
        return ret;
    }
}