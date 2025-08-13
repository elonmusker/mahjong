package com.ddm.common.proto.c2s.iclass.zzmj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;


public class SZZMJ_RoomRecord<T> extends BaseSendMsg {
 
    public List<T> records;
    public static <T>SZZMJ_RoomRecord make(List<T> records) {
    	SZZMJ_RoomRecord ret = new SZZMJ_RoomRecord();
        ret.records = records;

        return ret;
    

    }
}