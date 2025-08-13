package com.ddm.common.proto.c2s.iclass.ygmj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;


public class SYGMJ_SetStart<T> extends BaseSendMsg {
    
    public long roomID;
    public T setInfo;


    public static <T>SYGMJ_SetStart make(long roomID, T setInfo) {
    	SYGMJ_SetStart ret = new SYGMJ_SetStart();
        ret.roomID = roomID;
        ret.setInfo = setInfo;
        //打印数组看看
       
        return ret;
    }
}