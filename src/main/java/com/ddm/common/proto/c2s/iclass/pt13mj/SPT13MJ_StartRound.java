package com.ddm.common.proto.c2s.iclass.pt13mj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class SPT13MJ_StartRound<T> extends BaseSendMsg {
    
    public long roomID;
    public T room_SetWait;


    public static <T>SPT13MJ_StartRound make(long roomID, T room_SetWait) {
    	SPT13MJ_StartRound ret = new SPT13MJ_StartRound();
        ret.roomID = roomID;
        ret.room_SetWait = room_SetWait;

        return ret;
    

    }
}