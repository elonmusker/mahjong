package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;


public class S1020_GetDailyRefreshValue extends BaseSendMsg {
    
    public List<Integer> values;


    public static S1020_GetDailyRefreshValue make(List<Integer> values) {
        S1020_GetDailyRefreshValue ret = new S1020_GetDailyRefreshValue();
        ret.values = values;

        return ret;
    

    }
}