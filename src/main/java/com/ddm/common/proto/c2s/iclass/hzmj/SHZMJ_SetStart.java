package com.ddm.common.proto.c2s.iclass.hzmj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SHZMJ_SetStart<T> extends BaseSendMsg {
    
    public long roomID;
    public T setInfo;


    public static <T>SHZMJ_SetStart make(long roomID, T setInfo) {
    	SHZMJ_SetStart ret = new SHZMJ_SetStart();
        ret.roomID = roomID;
        ret.setInfo = setInfo;
        //打印数组看看
       
        return ret;
    }
}