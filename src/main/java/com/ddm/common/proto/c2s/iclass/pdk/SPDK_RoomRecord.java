package com.ddm.common.proto.c2s.iclass.pdk;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.pdk.PDKRoom_SetEnd;

import java.util.List;


public class SPDK_RoomRecord extends BaseSendMsg {

    public List<PDKRoom_SetEnd> records;


    public static SPDK_RoomRecord make(List<PDKRoom_SetEnd> records) {
        SPDK_RoomRecord ret = new SPDK_RoomRecord();
        ret.records = records;

        return ret;


    }
}