package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;


public class SBase_PosLeave extends BaseSendMsg {
    
    public long roomID;
    public int pos;
    public boolean beKick;
    public GameType gameType;
    public long ownerID;


    public static SBase_PosLeave make(long roomID, int pos, boolean beKick, GameType gameType,long ownerID) {
    	SBase_PosLeave ret = new SBase_PosLeave();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.beKick = beKick;
        ret.gameType = gameType;
        ret.ownerID = ownerID;
        return ret;
    

    }
}