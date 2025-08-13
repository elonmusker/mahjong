package com.ddm.common.proto.c2s.iclass.arena;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class CArena_QueryCourtType extends BaseSendMsg {
	public int courtType;
	public int gameType;

	public static CArena_QueryCourtType make(int courtType, int gameType) {
		CArena_QueryCourtType ret = new CArena_QueryCourtType();
		ret.courtType = courtType;
		ret.gameType = gameType;
		return ret;
	}
}
