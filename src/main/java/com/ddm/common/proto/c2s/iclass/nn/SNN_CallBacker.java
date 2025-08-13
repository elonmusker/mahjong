package com.ddm.common.proto.c2s.iclass.nn;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 叫庄
 * @author zaf
 *
 */
public class SNN_CallBacker extends BaseSendMsg {
    
    public long roomID;
    public int pos; 
    public int callBackerNum;//抢庄倍数

    public static SNN_CallBacker make(long roomID, int pos,  int callBackerNum) {
        SNN_CallBacker ret = new SNN_CallBacker();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.callBackerNum = callBackerNum;
        return ret;
    }
}