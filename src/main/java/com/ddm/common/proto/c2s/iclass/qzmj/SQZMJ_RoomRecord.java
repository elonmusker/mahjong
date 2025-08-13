package com.ddm.common.proto.c2s.iclass.qzmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;
public class SQZMJ_RoomRecord<T> extends BaseSendMsg {
 
    public List<T> records;
    public static <T>SQZMJ_RoomRecord make(List<T> records) {
    	SQZMJ_RoomRecord ret = new SQZMJ_RoomRecord();
        ret.records = records;

        return ret;
    

    }
}