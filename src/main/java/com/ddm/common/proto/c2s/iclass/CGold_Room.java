package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 练习场的房间
 * @author Huaxing
 *
 */
public class CGold_Room extends BaseSendMsg {
	public int practiceId;
	
    public static CGold_Room make(int practiceId) {
    	CGold_Room ret = new CGold_Room();
    	ret.practiceId = practiceId;

        return ret;
    }
}
