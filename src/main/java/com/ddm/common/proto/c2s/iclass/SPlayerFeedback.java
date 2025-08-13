package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SPlayerFeedback extends BaseSendMsg {
	public boolean msg ;
	public static SPlayerFeedback make(boolean msg) {
    	SPlayerFeedback ret = new SPlayerFeedback();
    	ret.msg = msg;
        return ret;
   
    }
}
