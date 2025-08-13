package com.ddm.common.proto.c2s.iclass.lymj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.lymj.LYMJRoom_SetEnd;

import java.util.List;


public class SLYMJ_RoomRecord extends BaseSendMsg {
    
    public List<LYMJRoom_SetEnd> records;


    public static SLYMJ_RoomRecord make(List<LYMJRoom_SetEnd> records) {
    	SLYMJ_RoomRecord ret = new SLYMJ_RoomRecord();
        ret.records = records;

        return ret;
    

    }
}