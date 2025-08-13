package com.ddm.common.proto.c2s.iclass.sg;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.sg.SGRoom_SetEnd;

import java.util.List;


public class SSG_RoomRecord extends BaseSendMsg {

    public List<SGRoom_SetEnd> records;


    public static SSG_RoomRecord make(List<SGRoom_SetEnd> records) {
        SSG_RoomRecord ret = new SSG_RoomRecord();
        ret.records = records;

        return ret;


    }
}