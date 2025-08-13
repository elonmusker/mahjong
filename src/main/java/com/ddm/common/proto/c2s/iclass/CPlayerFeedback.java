package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class CPlayerFeedback extends BaseSendMsg {
	
	public String msg;
	
    public static CPlayerFeedback make(String msg) {
    	CPlayerFeedback ret = new CPlayerFeedback();
    	ret.msg = msg;
        return ret;
   
    }
}
