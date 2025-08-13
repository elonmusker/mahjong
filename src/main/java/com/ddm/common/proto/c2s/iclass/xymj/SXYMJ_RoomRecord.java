package com.ddm.common.proto.c2s.iclass.xymj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;


public class SXYMJ_RoomRecord<T> extends BaseSendMsg {
 
    public List<T> records;
    public static <T>SXYMJ_RoomRecord make(List<T> records) {
    	SXYMJ_RoomRecord ret = new SXYMJ_RoomRecord();
        ret.records = records;

        return ret;
    

    }
}