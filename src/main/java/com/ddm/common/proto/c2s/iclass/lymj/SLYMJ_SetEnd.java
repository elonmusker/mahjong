package com.ddm.common.proto.c2s.iclass.lymj;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.lymj.LYMJRoom_SetEnd;

public class SLYMJ_SetEnd extends BaseSendMsg {
    
    public long roomID;
    public LYMJRoom_SetEnd setEnd;


    public static SLYMJ_SetEnd make(long roomID, LYMJRoom_SetEnd setEnd) {
    	SLYMJ_SetEnd ret = new SLYMJ_SetEnd();
        ret.roomID = roomID;
        ret.setEnd = setEnd;

        return ret;
    

    }
}