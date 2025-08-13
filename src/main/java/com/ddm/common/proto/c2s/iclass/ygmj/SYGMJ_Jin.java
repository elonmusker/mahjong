package com.ddm.common.proto.c2s.iclass.ygmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SYGMJ_Jin extends BaseSendMsg {
	public long roomID;
	public int jin;
	public int jin2;
	public int jinJin;
	public int normalMoCnt = 0; // 普通摸牌数量
	public int gangMoCnt = 0; // 杠后摸牌数量

	public static SYGMJ_Jin make(long roomID, int jin, int jin2, int jinJin, int normalMoCnt, int gangMoCnt) {
		SYGMJ_Jin ret = new SYGMJ_Jin();
		ret.roomID = roomID;
		ret.jin = jin;
		ret.jin2 = jin2;
		ret.jinJin = jinJin;
		ret.normalMoCnt = normalMoCnt;
		ret.gangMoCnt = gangMoCnt;

		return ret;

	}
}
