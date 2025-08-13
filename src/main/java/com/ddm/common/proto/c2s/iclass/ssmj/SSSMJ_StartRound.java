package com.ddm.common.proto.c2s.iclass.ssmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class SSSMJ_StartRound<T> extends BaseSendMsg {
    
    public long roomID;
    public T room_SetWait;


    public static <T>SSSMJ_StartRound make(long roomID, T room_SetWait) {
    	SSSMJ_StartRound ret = new SSSMJ_StartRound();
        ret.roomID = roomID;
        ret.room_SetWait = room_SetWait;

        return ret;
    

    }
}