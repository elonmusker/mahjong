package com.ddm.common.proto.c2s.iclass.sg;

/**
 * 叫庄
 * @author zaf
 *
 */
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class SSG_CallBacker extends BaseSendMsg {
    
    public long roomID;
    public int pos; 
    public int callBackerNum;//抢庄倍数

    public static SSG_CallBacker make(long roomID, int pos,  int callBackerNum) {
        SSG_CallBacker ret = new SSG_CallBacker();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.callBackerNum = callBackerNum;
        return ret;
    }
}