package com.ddm.common.proto.c2s.iclass.fzmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;


public class SFZMJ_RoomRecord<T> extends BaseSendMsg {
 
    public List<T> records;
    public static <T>SFZMJ_RoomRecord make(List<T> records) {
    	SFZMJ_RoomRecord ret = new SFZMJ_RoomRecord();
        ret.records = records;

        return ret;
    

    }
}