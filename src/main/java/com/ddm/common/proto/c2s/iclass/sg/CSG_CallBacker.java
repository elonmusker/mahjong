package com.ddm.common.proto.c2s.iclass.sg;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class CSG_CallBacker extends BaseSendMsg {
    
    public long roomID;
    public int pos; 
    public int callBackerNum;//抢庄倍数

    public static CSG_CallBacker make(long roomID, int pos,  int callBackerNum) {
        CSG_CallBacker ret = new CSG_CallBacker();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.callBackerNum = callBackerNum;
        return ret;
    

    }
}