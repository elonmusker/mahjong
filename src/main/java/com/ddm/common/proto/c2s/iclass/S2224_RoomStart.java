package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class S2224_RoomStart extends BaseSendMsg {
    
    public long roomID;


    public static S2224_RoomStart make(long roomID) {
        S2224_RoomStart ret = new S2224_RoomStart();
        ret.roomID = roomID;

        return ret;
    

    }
}