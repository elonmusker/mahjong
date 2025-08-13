package com.ddm.common.proto.c2s.iclass.qzmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class SQZMJ_SetStart<T> extends BaseSendMsg {
    
    public long roomID;
    public T setInfo;


    public static <T>SQZMJ_SetStart make(long roomID, T setInfo) {
    	SQZMJ_SetStart ret = new SQZMJ_SetStart();
        ret.roomID = roomID;
        ret.setInfo = setInfo;
        //打印数组看看
       
        return ret;
    }
}