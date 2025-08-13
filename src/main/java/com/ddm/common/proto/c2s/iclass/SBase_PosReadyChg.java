package com.ddm.common.proto.c2s.iclass;
import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SBase_PosReadyChg extends BaseSendMsg {
    
    public long roomID;
    public int pos;
    public boolean isReady;
    public GameType gameType;


    public static SBase_PosReadyChg make(long roomID, int pos, boolean isReady, GameType gameType) {
    	SBase_PosReadyChg ret = new SBase_PosReadyChg();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.isReady = isReady;
        ret.gameType = gameType;

        return ret;
    

    }
}