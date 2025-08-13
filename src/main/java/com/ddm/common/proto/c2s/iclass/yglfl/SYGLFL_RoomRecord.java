package com.ddm.common.proto.c2s.iclass.yglfl;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.yglfl.YGLFLRoom_SetEnd;

import java.util.List;


public class SYGLFL_RoomRecord extends BaseSendMsg {

    public List<YGLFLRoom_SetEnd> records;


    public static SYGLFL_RoomRecord make(List<YGLFLRoom_SetEnd> records) {
        SYGLFL_RoomRecord ret = new SYGLFL_RoomRecord();
        ret.records = records;

        return ret;


    }
}