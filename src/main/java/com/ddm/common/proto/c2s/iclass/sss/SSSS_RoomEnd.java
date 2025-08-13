package com.ddm.common.proto.c2s.iclass.sss;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.sss.SSSRoom_Record;

public class SSSS_RoomEnd extends BaseSendMsg {
    
    public SSSRoom_Record record;


    public static SSSS_RoomEnd make(SSSRoom_Record record) {
        SSSS_RoomEnd ret = new SSSS_RoomEnd();
        ret.record = record;

        return ret;
    

    }
}