package com.ddm.common.proto.c2s.iclass.pdk;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.common.pocker.PKRoom_Record;


public class SPDK_RoomEnd extends BaseSendMsg {

    public PKRoom_Record record;
    //public List<NNRoom_SetEnd> records;

    public static SPDK_RoomEnd make(PKRoom_Record record/*, List<NNRoom_SetEnd> records*/) {
        SPDK_RoomEnd ret = new SPDK_RoomEnd();
        ret.record = record;
        //ret.records = records;
        return ret;


    }
}