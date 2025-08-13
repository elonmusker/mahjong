package com.ddm.common.proto.c2s.iclass.nn;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 下注
 * @author zaf
 *
 */
public class SNN_AddBet extends BaseSendMsg {
    
    public long roomID;
    public int pos; 
    public int addBet;

    public static SNN_AddBet make(long roomID, int pos, int addBet) {
        SNN_AddBet ret = new SNN_AddBet();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.addBet = addBet;
        return ret;
    

    }
}