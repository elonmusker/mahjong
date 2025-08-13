package com.ddm.common.proto.c2s.iclass.xmmj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class SXMMJ_StartRound<T> extends BaseSendMsg {
    
    public long roomID;
    public T room_SetWait;


    public static <T>SXMMJ_StartRound make(long roomID, T room_SetWait) {
    	SXMMJ_StartRound ret = new SXMMJ_StartRound();
        ret.roomID = roomID;
        ret.room_SetWait = room_SetWait;

        return ret;
    

    }
}