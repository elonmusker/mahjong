package com.ddm.common.proto.c2s.iclass.zzmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 分饼
 * @author Huaxing
 *
 */
public class SZZMJ_FenBing  extends BaseSendMsg {
	public long roomID;
	
    public static SZZMJ_FenBing make(long roomID) {
    	SZZMJ_FenBing ret = new SZZMJ_FenBing();
        ret.roomID = roomID;
        return ret;
    

    }
}
