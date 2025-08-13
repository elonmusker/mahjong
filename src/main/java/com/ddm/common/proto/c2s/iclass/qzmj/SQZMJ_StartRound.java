package com.ddm.common.proto.c2s.iclass.qzmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class SQZMJ_StartRound<T> extends BaseSendMsg {
    
    public long roomID;
    public T room_SetWait;


    public static <T>SQZMJ_StartRound make(long roomID, T room_SetWait) {
    	SQZMJ_StartRound ret = new SQZMJ_StartRound();
        ret.roomID = roomID;
        ret.room_SetWait = room_SetWait;

        return ret;
    

    }
}