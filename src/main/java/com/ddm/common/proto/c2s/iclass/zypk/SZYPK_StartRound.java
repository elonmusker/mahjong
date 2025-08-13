package com.ddm.common.proto.c2s.iclass.zypk;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;


public class SZYPK_StartRound<T> extends BaseSendMsg {
    
    public long roomID;
    public T room_SetWait;


    public static <T>SZYPK_StartRound make(long roomID, T room_SetWait) {
    	SZYPK_StartRound ret = new SZYPK_StartRound();
        ret.roomID = roomID;
        ret.room_SetWait = room_SetWait;

        return ret;
    

    }
}