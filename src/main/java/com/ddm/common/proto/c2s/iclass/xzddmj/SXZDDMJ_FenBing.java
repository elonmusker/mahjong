package com.ddm.common.proto.c2s.iclass.xzddmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 分饼
 * @author Huaxing
 *
 */
public class SXZDDMJ_FenBing  extends BaseSendMsg {
	public long roomID;
	
    public static SXZDDMJ_FenBing make(long roomID) {
    	SXZDDMJ_FenBing ret = new SXZDDMJ_FenBing();
        ret.roomID = roomID;
        return ret;
    

    }
}
