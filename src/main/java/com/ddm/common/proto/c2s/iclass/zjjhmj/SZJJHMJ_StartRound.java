package com.ddm.common.proto.c2s.iclass.zjjhmj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;


public class SZJJHMJ_StartRound<T> extends BaseSendMsg {
    
    public long roomID;
    public T room_SetWait;


    public static <T>SZJJHMJ_StartRound make(long roomID, T room_SetWait) {
    	SZJJHMJ_StartRound ret = new SZJJHMJ_StartRound();
        ret.roomID = roomID;
        ret.room_SetWait = room_SetWait;

        return ret;
    

    }
}