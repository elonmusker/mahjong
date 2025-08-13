package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseRoom_RecordSet;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;

public class SBase_RoomRecordDetail extends BaseSendMsg {
   
    public List<BaseRoom_RecordSet> records;
    
    public static SBase_RoomRecordDetail make(List<BaseRoom_RecordSet> records) {
    	SBase_RoomRecordDetail ret = new SBase_RoomRecordDetail();
        ret.records = records;

        return ret;
    

    }
}