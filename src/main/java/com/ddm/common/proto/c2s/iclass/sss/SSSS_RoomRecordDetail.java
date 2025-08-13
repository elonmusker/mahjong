package com.ddm.common.proto.c2s.iclass.sss;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.sss.SSSRoom_RecordSet;

import java.util.List;

public class SSSS_RoomRecordDetail extends BaseSendMsg {
    
    public List<SSSRoom_RecordSet> records;


    public static SSSS_RoomRecordDetail make(List<SSSRoom_RecordSet> records) {
        SSSS_RoomRecordDetail ret = new SSSS_RoomRecordDetail();
        ret.records = records;

        return ret;
    

    }
}