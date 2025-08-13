package com.ddm.common.proto.c2s.iclass.hzmj;


import com.ddm.common.cenum.mj.MJCEnum;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SHZMJ_PosOpCard<T> extends BaseSendMsg {
    
    public long roomID;
    public int pos;
    public T set_Pos;
    public MJCEnum.OpType opType;
    public int opCard;
    public boolean isFlash;


    public static <T>SHZMJ_PosOpCard make(long roomID, int pos, T set_Pos, MJCEnum.OpType opType, int opCard, boolean isFlash) {
    	SHZMJ_PosOpCard ret = new SHZMJ_PosOpCard();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.set_Pos = set_Pos;
        ret.opType = opType;
        ret.opCard = opCard;
        ret.isFlash = isFlash;

        return ret;
    

    }
}