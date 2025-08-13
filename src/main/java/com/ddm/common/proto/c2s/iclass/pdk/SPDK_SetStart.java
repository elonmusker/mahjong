package com.ddm.common.proto.c2s.iclass.pdk;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.pdk.PDKRoom_Set;

/**
 * 一局游戏开始
 * @author zaf
 * */
public class SPDK_SetStart extends BaseSendMsg {

    public long roomID;
    public PDKRoom_Set setInfo;

    public static SPDK_SetStart make(long roomID, PDKRoom_Set setInfo) {
        SPDK_SetStart ret = new SPDK_SetStart();
        ret.roomID = roomID;
        ret.setInfo = setInfo;
        return ret;
    }
}