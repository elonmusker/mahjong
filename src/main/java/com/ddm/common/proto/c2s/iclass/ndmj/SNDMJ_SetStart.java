package com.ddm.common.proto.c2s.iclass.ndmj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SNDMJ_SetStart<T> extends BaseSendMsg {
    
    public long roomID;
    public T setInfo;


    public static <T>SNDMJ_SetStart make(long roomID, T setInfo) {
    	SNDMJ_SetStart ret = new SNDMJ_SetStart();
        ret.roomID = roomID;
        ret.setInfo = setInfo;
        //打印数组看看
       
        return ret;
    }
}