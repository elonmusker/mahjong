package com.ddm.common.proto.c2s.iclass.sg;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.sg.SGRoom_Set;

/**
 * 一局游戏开始
 * @author zaf
 * */
public class SSG_SetStart extends BaseSendMsg {

    public long roomID;
    public SGRoom_Set setInfo;

    public static SSG_SetStart make(long roomID, SGRoom_Set setInfo) {
        SSG_SetStart ret = new SSG_SetStart();
        ret.roomID = roomID;
        ret.setInfo = setInfo;
        return ret;
    }
}