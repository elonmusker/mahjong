package com.ddm.common.proto.c2s.iclass;


/*
 * 获取房间信息
 * @author zaf
 * */

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class CBase_GetRoomInfo extends BaseSendMsg {
    
    public long roomID;


    public static CBase_GetRoomInfo make(long roomID) {
        CBase_GetRoomInfo ret = new CBase_GetRoomInfo();
        ret.roomID = roomID;

        return ret;
    

    }
}