package com.ddm.common.proto.c2s.iclass.xymj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class SXYMJ_StartRound<T> extends BaseSendMsg {
    
    public long roomID;
    public T room_SetWait;


    public static <T>SXYMJ_StartRound make(long roomID, T room_SetWait) {
    	SXYMJ_StartRound ret = new SXYMJ_StartRound();
        ret.roomID = roomID;
        ret.room_SetWait = room_SetWait;

        return ret;
    

    }
}