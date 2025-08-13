package com.ddm.common.proto.c2s.iclass.lymj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.lymj.LYMJRoom_Set;

public class SLYMJ_SetStart extends BaseSendMsg {
    
    public long roomID;
    public LYMJRoom_Set setInfo;


    public static SLYMJ_SetStart make(long roomID, LYMJRoom_Set setInfo) {
    	SLYMJ_SetStart ret = new SLYMJ_SetStart();
        ret.roomID = roomID;
        ret.setInfo = setInfo;
        //打印数组看看
       
        return ret;
    }
}