package com.ddm.common.proto.c2s.iclass.pt13mj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;


public class SPT13MJ_RoomRecord<T> extends BaseSendMsg {
 
    public List<T> records;
    public static <T>SPT13MJ_RoomRecord make(List<T> records) {
    	SPT13MJ_RoomRecord ret = new SPT13MJ_RoomRecord();
        ret.records = records;

        return ret;
    

    }
}