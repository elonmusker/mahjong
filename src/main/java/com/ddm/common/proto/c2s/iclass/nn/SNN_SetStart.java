package com.ddm.common.proto.c2s.iclass.nn;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.nn.NNRoom_Set;

/**
 * 一局游戏开始
 * @author zaf
 * */
public class SNN_SetStart extends BaseSendMsg {
    
    public long roomID;
    public NNRoom_Set setInfo;

    public static SNN_SetStart make(long roomID, NNRoom_Set setInfo) {
        SNN_SetStart ret = new SNN_SetStart();
        ret.roomID = roomID;
        ret.setInfo = setInfo;      
        return ret;
    }
}