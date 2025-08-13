package com.ddm.common.proto.c2s.iclass.ptmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;
public class SPTMJ_RoomRecord<T> extends BaseSendMsg {
 
    public List<T> records;
    public static <T>SPTMJ_RoomRecord make(List<T> records) {
    	SPTMJ_RoomRecord ret = new SPTMJ_RoomRecord();
        ret.records = records;

        return ret;
    

    }
}