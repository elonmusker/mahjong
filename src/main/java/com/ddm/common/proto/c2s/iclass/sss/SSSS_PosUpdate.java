package com.ddm.common.proto.c2s.iclass.sss;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.sss.SSSRoom_Pos;

public class SSSS_PosUpdate extends BaseSendMsg {
    
    public long roomID;
    public int pos;
    public SSSRoom_Pos posInfo;


    public static SSSS_PosUpdate make(long roomID, int pos, SSSRoom_Pos posInfo) {
        SSSS_PosUpdate ret = new SSSS_PosUpdate();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.posInfo = posInfo;

        return ret;
    

    }
}