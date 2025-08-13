package com.ddm.common.proto.c2s.iclass.ptmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 分饼
 * @author Huaxing
 *
 */
public class SPTMJ_FenBing  extends BaseSendMsg {
	public long roomID;
	
    public static SPTMJ_FenBing make(long roomID) {
    	SPTMJ_FenBing ret = new SPTMJ_FenBing();
        ret.roomID = roomID;
        return ret;
    

    }
}
