package com.ddm.common.proto.c2s.iclass.zjjhmj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;


public class SZJJHMJ_SetStart<T> extends BaseSendMsg {
    
    public long roomID;
    public T setInfo;


    public static <T>SZJJHMJ_SetStart make(long roomID, T setInfo) {
    	SZJJHMJ_SetStart ret = new SZJJHMJ_SetStart();
        ret.roomID = roomID;
        ret.setInfo = setInfo;
        //打印数组看看
       
        return ret;
    }
}