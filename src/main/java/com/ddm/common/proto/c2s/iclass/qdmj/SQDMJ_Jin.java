package com.ddm.common.proto.c2s.iclass.qdmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SQDMJ_Jin extends BaseSendMsg {
	public long roomID;
	public int jin;
	public int jin2;
	public int jinJin;
	public int normalMoCnt = 0; // 普通摸牌数量
	public int gangMoCnt = 0; // 杠后摸牌数量
	public static SQDMJ_Jin make(long roomID,int jin,int jin2,int jinJin, int normalMoCnt,int gangMoCnt) {
		SQDMJ_Jin ret = new SQDMJ_Jin();
    	ret.roomID = roomID;
    	ret.jin = jin;
    	ret.jin2 = jin2;
		ret.jinJin = jinJin;
    	ret.normalMoCnt = normalMoCnt;
    	ret.gangMoCnt = gangMoCnt;

        return ret;
	    
	}
}
