package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;


public class SBase_PosContinueGame extends BaseSendMsg {
    
    public long roomID;
    public int pos;
    public GameType gameType;

    public static SBase_PosContinueGame make(long roomID, int pos, GameType gameType) {
    	SBase_PosContinueGame ret = new SBase_PosContinueGame();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.gameType = gameType;
        return ret;
    

    }
}