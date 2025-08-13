package com.ddm.common.proto.c2s.iclass.ndmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;


public class SNDMJ_RoomRecord<T> extends BaseSendMsg {
 
    public List<T> records;
    public static <T>SNDMJ_RoomRecord make(List<T> records) {
    	SNDMJ_RoomRecord ret = new SNDMJ_RoomRecord();
        ret.records = records;

        return ret;
    

    }
}