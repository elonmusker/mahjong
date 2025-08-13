package com.ddm.common.proto.c2s.iclass.ssmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class SSSMJ_SetStart<T> extends BaseSendMsg {
    
    public long roomID;
    public T setInfo;


    public static <T>SSSMJ_SetStart make(long roomID, T setInfo) {
    	SSSMJ_SetStart ret = new SSSMJ_SetStart();
        ret.roomID = roomID;
        ret.setInfo = setInfo;
        //打印数组看看
       
        return ret;
    }
}