package com.ddm.common.proto.c2s.iclass.sss;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class SSSS_CreateRoom extends BaseSendMsg {
    
    public long roomID;
    public String roomKey;


    public static SSSS_CreateRoom make(long roomID, String roomKey) {
        SSSS_CreateRoom ret = new SSSS_CreateRoom();
        ret.roomID = roomID;
        ret.roomKey = roomKey;

        return ret;
    

    }
}