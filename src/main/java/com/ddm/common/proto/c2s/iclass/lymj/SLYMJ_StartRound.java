package com.ddm.common.proto.c2s.iclass.lymj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.lymj.LYMJRoom_SetRound;

public class SLYMJ_StartRound extends BaseSendMsg {
    
    public long roomID;
    public LYMJRoom_SetRound room_SetWait;


    public static SLYMJ_StartRound make(long roomID, LYMJRoom_SetRound room_SetWait) {
    	SLYMJ_StartRound ret = new SLYMJ_StartRound();
        ret.roomID = roomID;
        ret.room_SetWait = room_SetWait;

        return ret;
    

    }
}