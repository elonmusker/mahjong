package com.ddm.common.proto.c2s.iclass.zzmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SZZMJ_Jin extends BaseSendMsg {
	public long roomID;
	public int jin;
	public int jin2;
	public int normalMoCnt = 0; // 普通摸牌数量
	public int gangMoCnt = 0; // 杠后摸牌数量
	public static SZZMJ_Jin make(long roomID,int jin,int jin2,int normalMoCnt,int gangMoCnt) {
		SZZMJ_Jin ret = new SZZMJ_Jin();
    	ret.roomID = roomID;
    	ret.jin = jin;
    	ret.jin2 = jin2;
    	ret.normalMoCnt = normalMoCnt;
    	ret.gangMoCnt = gangMoCnt;

        return ret;
	    
	}
}
