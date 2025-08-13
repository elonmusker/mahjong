package com.ddm.common.proto.c2s.iclass.xzddmj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;


public class SXZDDMJ_RoomRecord<T> extends BaseSendMsg {
 
    public List<T> records;
    public static <T>SXZDDMJ_RoomRecord make(List<T> records) {
    	SXZDDMJ_RoomRecord ret = new SXZDDMJ_RoomRecord();
        ret.records = records;

        return ret;
    

    }
}