package com.ddm.common.proto.c2s.iclass.npmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SNPMJ_StartRound<T> extends BaseSendMsg {

	public long roomID;
	public T room_SetWait;

	public static <T> SNPMJ_StartRound make(long roomID, T room_SetWait) {
		SNPMJ_StartRound ret = new SNPMJ_StartRound();
		ret.roomID = roomID;
		ret.room_SetWait = room_SetWait;

		return ret;

	}
}