package com.ddm.common.proto.c2s.iclass.namj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SNAMJ_StartRound<T> extends BaseSendMsg {
    
    public long roomID;
    public T room_SetWait;


    public static <T>SNAMJ_StartRound make(long roomID, T room_SetWait) {
    	SNAMJ_StartRound ret = new SNAMJ_StartRound();
        ret.roomID = roomID;
        ret.room_SetWait = room_SetWait;

        return ret;
    

    }
}