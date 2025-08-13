package com.ddm.common.proto.c2s.iclass.lymj;


import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.lymj.LYMJSet_Pos;

/**
 * 补花
 * @author Huaxing
 *
 */
public class SLYMJ_Applique extends BaseSendMsg {    
    public long roomID;
    public int pos;
    public OpType opType;
    public int opCard;
    public boolean isFlash;
    public LYMJSet_Pos set_Pos;

    
    public static SLYMJ_Applique make(long roomID,int pos,OpType opType,int opCard,boolean isFlash,LYMJSet_Pos set_Pos) {
    	SLYMJ_Applique ret = new SLYMJ_Applique();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.opType = opType;
        ret.opCard = opCard;
        ret.isFlash = isFlash;
        ret.set_Pos = set_Pos;
        return ret;
    

    }
}
