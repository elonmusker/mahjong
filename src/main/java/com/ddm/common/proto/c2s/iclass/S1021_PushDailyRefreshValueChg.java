package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class S1021_PushDailyRefreshValueChg extends BaseSendMsg {
    
    public int index;
    public int value;


    public static S1021_PushDailyRefreshValueChg make(int index, int value) {
        S1021_PushDailyRefreshValueChg ret = new S1021_PushDailyRefreshValueChg();
        ret.index = index;
        ret.value = value;

        return ret;
    

    }
}