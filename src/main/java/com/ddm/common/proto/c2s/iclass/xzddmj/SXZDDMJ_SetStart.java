package com.ddm.common.proto.c2s.iclass.xzddmj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;


public class SXZDDMJ_SetStart<T> extends BaseSendMsg {
    
    public long roomID;
    public T setInfo;


    public static <T>SXZDDMJ_SetStart make(long roomID, T setInfo) {
    	SXZDDMJ_SetStart ret = new SXZDDMJ_SetStart();
        ret.roomID = roomID;
        ret.setInfo = setInfo;
        //打印数组看看
       
        return ret;
    }
}