package com.ddm.common.proto.c2s.iclass.ssmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;

public class SSSMJ_RoomRecord<T> extends BaseSendMsg {
 
    public List<T> records;
    public static <T>SSSMJ_RoomRecord make(List<T> records) {
    	SSSMJ_RoomRecord ret = new SSSMJ_RoomRecord();
        ret.records = records;

        return ret;
    

    }
}