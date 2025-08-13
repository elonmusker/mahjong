package com.ddm.common.proto.c2s.iclass.xzddmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SXZDDMJ_Jin extends BaseSendMsg {
	public long roomID;
	public int jin;
	public int jin2;
	public int normalMoCnt = 0; // 普通摸牌数量
	public int gangMoCnt = 0; // 杠后摸牌数量
	public static SXZDDMJ_Jin make(long roomID,int jin,int jin2,int normalMoCnt,int gangMoCnt) {
		SXZDDMJ_Jin ret = new SXZDDMJ_Jin();
    	ret.roomID = roomID;
    	ret.jin = jin;
    	ret.jin2 = jin2;
    	ret.normalMoCnt = normalMoCnt;
    	ret.gangMoCnt = gangMoCnt;

        return ret;
	    
	}
}
