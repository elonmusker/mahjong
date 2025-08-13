package com.ddm.common.proto.c2s.iclass.sss;

import com.ddm.common.cenum.CEnum.SetState;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SSSS_SetEnd extends BaseSendMsg {
    
    public long roomID;
    public SetState setState;

    public static SSSS_SetEnd make(long roomID,SetState setState) {
    	SSSS_SetEnd ret = new SSSS_SetEnd();
        ret.roomID = roomID;
        ret.setState = setState;
        return ret;
    

    }
}