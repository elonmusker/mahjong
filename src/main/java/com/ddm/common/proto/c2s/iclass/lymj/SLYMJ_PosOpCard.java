package com.ddm.common.proto.c2s.iclass.lymj;


import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.lymj.LYMJSet_Pos;

public class SLYMJ_PosOpCard extends BaseSendMsg {
    
    public long roomID;
    public int pos;
    public LYMJSet_Pos set_Pos;
    public OpType opType;
    public int opCard;
    public boolean isFlash;


    public static SLYMJ_PosOpCard make(long roomID, int pos, LYMJSet_Pos set_Pos, OpType opType, int opCard, boolean isFlash) {
    	SLYMJ_PosOpCard ret = new SLYMJ_PosOpCard();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.set_Pos = set_Pos;
        ret.opType = opType;
        ret.opCard = opCard;
        ret.isFlash = isFlash;

        return ret;
    

    }
}