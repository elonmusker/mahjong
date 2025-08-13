package com.ddm.common.proto.c2s.iclass.ndmj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SNDMJ_StartRound<T> extends BaseSendMsg {
    
    public long roomID;
    public T room_SetWait;


    public static <T>SNDMJ_StartRound make(long roomID, T room_SetWait) {
    	SNDMJ_StartRound ret = new SNDMJ_StartRound();
        ret.roomID = roomID;
        ret.room_SetWait = room_SetWait;

        return ret;
    

    }
}