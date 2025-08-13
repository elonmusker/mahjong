package com.ddm.common.proto.c2s.iclass.namj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;


public class SNAMJ_RoomRecord<T> extends BaseSendMsg {
 
    public List<T> records;
    public static <T>SNAMJ_RoomRecord make(List<T> records) {
    	SNAMJ_RoomRecord ret = new SNAMJ_RoomRecord();
        ret.records = records;

        return ret;
    

    }
}