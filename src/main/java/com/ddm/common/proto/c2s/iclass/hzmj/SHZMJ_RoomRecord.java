package com.ddm.common.proto.c2s.iclass.hzmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;


public class SHZMJ_RoomRecord<T> extends BaseSendMsg {
 
    public List<T> records;
    public static <T>SHZMJ_RoomRecord make(List<T> records) {
    	SHZMJ_RoomRecord ret = new SHZMJ_RoomRecord();
        ret.records = records;

        return ret;
    

    }
}