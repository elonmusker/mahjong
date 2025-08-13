package com.ddm.common.proto.c2s.iclass.xymj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;


public class SXYMJ_SetStart<T> extends BaseSendMsg {
    
    public long roomID;
    public T setInfo;


    public static <T>SXYMJ_SetStart make(long roomID, T setInfo) {
    	SXYMJ_SetStart ret = new SXYMJ_SetStart();
        ret.roomID = roomID;
        ret.setInfo = setInfo;
        //打印数组看看
       
        return ret;
    }
}