package com.ddm.common.proto.c2s.iclass.ygmj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;


public class SYGMJ_StartRound<T> extends BaseSendMsg {
    
    public long roomID;
    public T room_SetWait;


    public static <T>SYGMJ_StartRound make(long roomID, T room_SetWait) {
    	SYGMJ_StartRound ret = new SYGMJ_StartRound();
        ret.roomID = roomID;
        ret.room_SetWait = room_SetWait;

        return ret;
    

    }
}