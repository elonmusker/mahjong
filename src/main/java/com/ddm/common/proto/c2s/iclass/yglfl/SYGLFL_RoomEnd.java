package com.ddm.common.proto.c2s.iclass.yglfl;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.common.pocker.PKRoom_Record;


public class SYGLFL_RoomEnd extends BaseSendMsg {

    public PKRoom_Record record;
    //public List<NNRoom_SetEnd> records;

    public static SYGLFL_RoomEnd make(PKRoom_Record record/*, List<NNRoom_SetEnd> records*/) {
        SYGLFL_RoomEnd ret = new SYGLFL_RoomEnd();
        ret.record = record;
        //ret.records = records;
        return ret;


    }
}