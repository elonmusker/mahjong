package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SBase_StartVoteDissolve extends BaseSendMsg {
    
    public long roomID;
    public int createPos;
    public int endSec;
    public GameType gameType;

    public static SBase_StartVoteDissolve make(long roomID, int createPos, int endSec, GameType gameType) {
    	SBase_StartVoteDissolve ret = new SBase_StartVoteDissolve();
        ret.roomID = roomID;
        ret.createPos = createPos;
        ret.endSec = endSec;
        ret.gameType = gameType;
        return ret;
    

    }
}