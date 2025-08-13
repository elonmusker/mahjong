package com.ddm.common.proto.c2s.iclass.qdmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 余干麻将 听牌看牌
 * 
 * @author Huaxing
 *
 */
public class CQDMJ_TingCard extends BaseSendMsg {
	public long roomID;
	public int posID = 0;
	public int jinCardNum = 0;

	public static CQDMJ_TingCard make(long roomID, int posID, int jinCardNum) {
		CQDMJ_TingCard ret = new CQDMJ_TingCard();
		ret.posID = posID;
		ret.jinCardNum = jinCardNum;
		return ret;

	}
}