package com.ddm.common.proto.c2s.iclass.zzmj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;


public class SZZMJ_StartRound<T> extends BaseSendMsg {
    
    public long roomID;
    public T room_SetWait;


    public static <T>SZZMJ_StartRound make(long roomID, T room_SetWait) {
    	SZZMJ_StartRound ret = new SZZMJ_StartRound();
        ret.roomID = roomID;
        ret.room_SetWait = room_SetWait;

        return ret;
    

    }
}