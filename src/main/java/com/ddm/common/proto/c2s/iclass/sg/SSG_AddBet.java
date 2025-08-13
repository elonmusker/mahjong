package com.ddm.common.proto.c2s.iclass.sg;

/**
 * 下注
 * @author zaf
 *
 */
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class SSG_AddBet extends BaseSendMsg {
    
    public long roomID;
    public int pos; 
    public int addBet;

    public static SSG_AddBet make(long roomID, int pos, int addBet) {
        SSG_AddBet ret = new SSG_AddBet();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.addBet = addBet;
        return ret;
    

    }
}