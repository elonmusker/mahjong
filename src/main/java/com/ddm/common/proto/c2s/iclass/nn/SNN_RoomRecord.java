package com.ddm.common.proto.c2s.iclass.nn;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.nn.NNRoom_SetEnd;

import java.util.List;


public class SNN_RoomRecord extends BaseSendMsg {
    
    public List<NNRoom_SetEnd> records;


    public static SNN_RoomRecord make(List<NNRoom_SetEnd> records) {
        SNN_RoomRecord ret = new SNN_RoomRecord();
        ret.records = records;

        return ret;
    

    }
}