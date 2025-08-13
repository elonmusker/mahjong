package com.ddm.common.proto.c2s.iclass.fzmj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SFZMJ_StartRound<T> extends BaseSendMsg {
    
    public long roomID;
    public T room_SetWait;


    public static <T>SFZMJ_StartRound make(long roomID, T room_SetWait) {
    	SFZMJ_StartRound ret = new SFZMJ_StartRound();
        ret.roomID = roomID;
        ret.room_SetWait = room_SetWait;

        return ret;
    

    }
}