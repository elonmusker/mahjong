package com.ddm.common.proto.c2s.iclass.ygmj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;


public class SYGMJ_RoomRecord<T> extends BaseSendMsg {
 
    public List<T> records;
    public static <T>SYGMJ_RoomRecord make(List<T> records) {
    	SYGMJ_RoomRecord ret = new SYGMJ_RoomRecord();
        ret.records = records;

        return ret;
    

    }
}