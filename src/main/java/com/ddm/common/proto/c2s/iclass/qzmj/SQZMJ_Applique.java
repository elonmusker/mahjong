package com.ddm.common.proto.c2s.iclass.qzmj;



import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 补花
 * @author Huaxing
 * @param <T>
 *
 */
public class SQZMJ_Applique<T> extends BaseSendMsg {    
    public long roomID;
    public int pos;
    public OpType opType;
    public int opCard;
    public boolean isFlash;
    public T set_Pos;

    
    public static <T>SQZMJ_Applique make(long roomID,int pos,OpType opType,int opCard,boolean isFlash,T set_Pos) {
    	SQZMJ_Applique ret = new SQZMJ_Applique();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.opType = opType;
        ret.opCard = opCard;
        ret.isFlash = isFlash;
        ret.set_Pos = set_Pos;
        return ret;
    

    }
}
