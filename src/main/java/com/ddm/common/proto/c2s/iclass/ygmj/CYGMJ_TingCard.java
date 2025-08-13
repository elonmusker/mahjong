package com.ddm.common.proto.c2s.iclass.ygmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 余干麻将 听牌看牌
 * 
 * @author Huaxing
 *
 */
public class CYGMJ_TingCard extends BaseSendMsg {
	public long roomID;
	public int posID = 0;
	public int jinCardNum = 0;

	public static CYGMJ_TingCard make(long roomID, int posID, int jinCardNum) {
		CYGMJ_TingCard ret = new CYGMJ_TingCard();
		ret.posID = posID;
		ret.jinCardNum = jinCardNum;
		return ret;

	}
}