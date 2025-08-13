package com.ddm.common.proto.c2s.iclass.lymj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 分饼
 * @author Huaxing
 *
 */
public class SLYMJ_FenBing  extends BaseSendMsg {
	public long roomID;
	
    public static SLYMJ_FenBing make(long roomID) {
    	SLYMJ_FenBing ret = new SLYMJ_FenBing();
        ret.roomID = roomID;
        return ret;
    

    }
}
