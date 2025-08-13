package com.ddm.common.proto.c2s.iclass.sss;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.sss.SSSRoom_SetRound;

public class SSSS_StartRound extends BaseSendMsg {
    
    public long roomID;
    public SSSRoom_SetRound room_SetWait;


    public static SSSS_StartRound make(long roomID, SSSRoom_SetRound room_SetWait) {
        SSSS_StartRound ret = new SSSS_StartRound();
        ret.roomID = roomID;
        ret.room_SetWait = room_SetWait;

        return ret;
    

    }
}