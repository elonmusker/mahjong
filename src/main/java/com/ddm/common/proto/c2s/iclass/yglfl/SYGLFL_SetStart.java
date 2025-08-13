package com.ddm.common.proto.c2s.iclass.yglfl;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.yglfl.YGLFLRoom_Set;

/**
 * 一局游戏开始
 * @author zaf
 * */
public class SYGLFL_SetStart extends BaseSendMsg {

    public long roomID;
    public YGLFLRoom_Set setInfo;

    public static SYGLFL_SetStart make(long roomID, YGLFLRoom_Set setInfo) {
        SYGLFL_SetStart ret = new SYGLFL_SetStart();
        ret.roomID = roomID;
        ret.setInfo = setInfo;
        return ret;
    }
}