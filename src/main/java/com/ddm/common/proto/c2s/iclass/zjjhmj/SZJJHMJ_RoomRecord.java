package com.ddm.common.proto.c2s.iclass.zjjhmj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;


public class SZJJHMJ_RoomRecord<T> extends BaseSendMsg {
 
    public List<T> records;
    public static <T>SZJJHMJ_RoomRecord make(List<T> records) {
    	SZJJHMJ_RoomRecord ret = new SZJJHMJ_RoomRecord();
        ret.records = records;

        return ret;
    

    }
}