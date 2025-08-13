package com.ddm.common.proto.c2s.iclass.lymj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.lymj.LYMJSet_Pos;

public class SLYMJ_PosGetCard extends BaseSendMsg {
    
    public long roomID;
    public int pos;
    public int normalMoCnt;
    public int gangMoCnt;
    public LYMJSet_Pos set_Pos;


    public static SLYMJ_PosGetCard make(long roomID, int pos, int normalMoCnt, int gangMoCnt, LYMJSet_Pos set_Pos) {
    	SLYMJ_PosGetCard ret = new SLYMJ_PosGetCard();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.normalMoCnt = normalMoCnt;
        ret.gangMoCnt = gangMoCnt;
        ret.set_Pos = set_Pos;

        return ret;
    

    }
}