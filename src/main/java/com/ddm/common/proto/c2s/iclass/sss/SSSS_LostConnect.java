package com.ddm.common.proto.c2s.iclass.sss;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SSSS_LostConnect extends BaseSendMsg {
    
    public long roomID;
    public long pid;
    public boolean isLostConnect;


    public static SSSS_LostConnect make(long roomID, long pid, boolean isLostConnect) {
    	SSSS_LostConnect ret = new SSSS_LostConnect();
        ret.roomID = roomID;
        ret.pid = pid;
        ret.isLostConnect = isLostConnect;

        return ret;
    

    }
}