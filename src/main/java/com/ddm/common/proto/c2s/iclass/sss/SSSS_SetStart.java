package com.ddm.common.proto.c2s.iclass.sss;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.sss.SSSRoom_Set;

public class SSSS_SetStart extends BaseSendMsg {
    
    public long roomID;
    public SSSRoom_Set setInfo;


    public static SSSS_SetStart make(long roomID, SSSRoom_Set setInfo) {
        SSSS_SetStart ret = new SSSS_SetStart();
        ret.roomID = roomID;
        ret.setInfo = setInfo;
        //打印数组看看
       
        return ret;
    }
}