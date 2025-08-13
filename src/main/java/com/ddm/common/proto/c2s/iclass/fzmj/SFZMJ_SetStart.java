package com.ddm.common.proto.c2s.iclass.fzmj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SFZMJ_SetStart<T> extends BaseSendMsg {
    
    public long roomID;
    public T setInfo;


    public static <T>SFZMJ_SetStart make(long roomID, T setInfo) {
    	SFZMJ_SetStart ret = new SFZMJ_SetStart();
        ret.roomID = roomID;
        ret.setInfo = setInfo;
        //打印数组看看
       
        return ret;
    }
}