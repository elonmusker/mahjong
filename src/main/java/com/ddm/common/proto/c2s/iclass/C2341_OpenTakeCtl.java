package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2341_OpenTakeCtl extends BaseSendMsg {
    
    public long roomID;
    public boolean isOpen;


    public static C2341_OpenTakeCtl make(long roomID, boolean isOpen) {
        C2341_OpenTakeCtl ret = new C2341_OpenTakeCtl();
        ret.roomID = roomID;
        ret.isOpen = isOpen;

        return ret;
    

    }
}