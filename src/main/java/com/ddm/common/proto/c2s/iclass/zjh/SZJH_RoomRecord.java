package com.ddm.common.proto.c2s.iclass.zjh;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.zjh.ZJHRoom_SetEnd;

import java.util.List;


public class SZJH_RoomRecord extends BaseSendMsg {
    
    public List<ZJHRoom_SetEnd> records;


    public static SZJH_RoomRecord make(List<ZJHRoom_SetEnd> records) {
        SZJH_RoomRecord ret = new SZJH_RoomRecord();
        ret.records = records;

        return ret;
    

    }
}