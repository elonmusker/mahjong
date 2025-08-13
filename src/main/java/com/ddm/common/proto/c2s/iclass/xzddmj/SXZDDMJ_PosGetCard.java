package com.ddm.common.proto.c2s.iclass.xzddmj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;


public class SXZDDMJ_PosGetCard<T> extends BaseSendMsg {
    
    public long roomID;
    public int pos;
    public int normalMoCnt;
    public int gangMoCnt;
    public T set_Pos;


    public static <T> SXZDDMJ_PosGetCard make(long roomID, int pos, int normalMoCnt, int gangMoCnt, T set_Pos) {
    	SXZDDMJ_PosGetCard ret = new SXZDDMJ_PosGetCard();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.normalMoCnt = normalMoCnt;
        ret.gangMoCnt = gangMoCnt;
        ret.set_Pos = set_Pos;

        return ret;
    

    }
}