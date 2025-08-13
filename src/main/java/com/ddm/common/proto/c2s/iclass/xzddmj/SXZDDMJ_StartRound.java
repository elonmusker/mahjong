package com.ddm.common.proto.c2s.iclass.xzddmj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;


public class SXZDDMJ_StartRound<T> extends BaseSendMsg {
    
    public long roomID;
    public T room_SetWait;


    public static <T>SXZDDMJ_StartRound make(long roomID, T room_SetWait) {
    	SXZDDMJ_StartRound ret = new SXZDDMJ_StartRound();
        ret.roomID = roomID;
        ret.room_SetWait = room_SetWait;

        return ret;
    

    }
}