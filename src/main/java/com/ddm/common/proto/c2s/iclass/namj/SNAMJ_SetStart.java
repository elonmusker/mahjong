package com.ddm.common.proto.c2s.iclass.namj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SNAMJ_SetStart<T> extends BaseSendMsg {
    
    public long roomID;
    public T setInfo;


    public static <T>SNAMJ_SetStart make(long roomID, T setInfo) {
    	SNAMJ_SetStart ret = new SNAMJ_SetStart();
        ret.roomID = roomID;
        ret.setInfo = setInfo;
        //打印数组看看
       
        return ret;
    }
}