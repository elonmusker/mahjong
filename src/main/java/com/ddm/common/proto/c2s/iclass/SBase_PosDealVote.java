package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SBase_PosDealVote extends BaseSendMsg {
    
    public long roomID;
    public int pos;
    public boolean agreeDissolve;
    public  GameType gameType;
    public static SBase_PosDealVote make(long roomID, int pos, boolean agreeDissolve, GameType gameType) {
    	SBase_PosDealVote ret = new SBase_PosDealVote();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.agreeDissolve = agreeDissolve;
        ret.gameType = gameType;

        return ret;
    

    }
}