package com.ddm.common.proto.c2s.iclass.xmmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;


public class SXMMJ_RoomRecord<T> extends BaseSendMsg {
    
    public List<T> records;


    public static <T>SXMMJ_RoomRecord make(List<T> records) {
    	SXMMJ_RoomRecord ret = new SXMMJ_RoomRecord();
        ret.records = records;

        return ret;
    

    }
}