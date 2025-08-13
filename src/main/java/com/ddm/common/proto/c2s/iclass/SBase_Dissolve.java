package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SBase_Dissolve extends BaseSendMsg {
    
    public long roomID;
    public boolean ownnerForce;
    public GameType gameType;


    public static SBase_Dissolve make(long roomID, boolean ownnerForce, GameType gameType) {
    	SBase_Dissolve ret = new SBase_Dissolve();
        ret.roomID = roomID;
        ret.ownnerForce = ownnerForce;
        ret.gameType = gameType;
        return ret;
    

    }
}