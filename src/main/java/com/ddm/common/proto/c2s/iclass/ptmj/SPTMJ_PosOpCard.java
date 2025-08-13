package com.ddm.common.proto.c2s.iclass.ptmj;


import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class SPTMJ_PosOpCard<T> extends BaseSendMsg {
    
    public long roomID;
    public int pos;
    public T set_Pos;
    public OpType opType;
    public int opCard;
    public boolean isFlash;


    public static <T>SPTMJ_PosOpCard make(long roomID, int pos, T set_Pos, OpType opType, int opCard, boolean isFlash) {
    	SPTMJ_PosOpCard ret = new SPTMJ_PosOpCard();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.set_Pos = set_Pos;
        ret.opType = opType;
        ret.opCard = opCard;
        ret.isFlash = isFlash;

        return ret;
    

    }
}