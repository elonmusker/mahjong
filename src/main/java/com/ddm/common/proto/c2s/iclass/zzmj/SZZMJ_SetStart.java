package com.ddm.common.proto.c2s.iclass.zzmj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;


public class SZZMJ_SetStart<T> extends BaseSendMsg {
    
    public long roomID;
    public T setInfo;


    public static <T>SZZMJ_SetStart make(long roomID, T setInfo) {
    	SZZMJ_SetStart ret = new SZZMJ_SetStart();
        ret.roomID = roomID;
        ret.setInfo = setInfo;
        //打印数组看看
       
        return ret;
    }
}