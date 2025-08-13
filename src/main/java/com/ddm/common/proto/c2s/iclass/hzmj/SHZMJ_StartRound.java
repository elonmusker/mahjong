package com.ddm.common.proto.c2s.iclass.hzmj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SHZMJ_StartRound<T> extends BaseSendMsg {
    
    public long roomID;
    public T room_SetWait;


    public static <T>SHZMJ_StartRound make(long roomID, T room_SetWait) {
    	SHZMJ_StartRound ret = new SHZMJ_StartRound();
        ret.roomID = roomID;
        ret.room_SetWait = room_SetWait;

        return ret;
    

    }
}