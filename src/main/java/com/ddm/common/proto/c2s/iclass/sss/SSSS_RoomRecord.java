package com.ddm.common.proto.c2s.iclass.sss;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.sss.SSSRoomSet_End;

import java.util.List;

public class SSSS_RoomRecord extends BaseSendMsg {
    
    public List<SSSRoomSet_End> records;


    public static SSSS_RoomRecord make(List<SSSRoomSet_End> records) {
        SSSS_RoomRecord ret = new SSSS_RoomRecord();
        ret.records = records;

        return ret;
    

    }
}