package com.ddm.common.proto.c2s.iclass.nn;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.common.pocker.PKRoom_Record;


public class SNN_RoomEnd extends BaseSendMsg {

    public PKRoom_Record record;
    //public List<NNRoom_SetEnd> records;

    public static SNN_RoomEnd make(PKRoom_Record record/*, List<NNRoom_SetEnd> records*/) {
        SNN_RoomEnd ret = new SNN_RoomEnd();
        ret.record = record;
        //ret.records = records;
        return ret;


    }
}