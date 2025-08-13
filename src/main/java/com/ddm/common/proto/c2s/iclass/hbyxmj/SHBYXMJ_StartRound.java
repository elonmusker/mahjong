package com.ddm.common.proto.c2s.iclass.hbyxmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SHBYXMJ_StartRound<T> extends BaseSendMsg {

	public long roomID;
	public T room_SetWait;

	public static <T> SHBYXMJ_StartRound make(long roomID, T room_SetWait) {
		SHBYXMJ_StartRound ret = new SHBYXMJ_StartRound();
		ret.roomID = roomID;
		ret.room_SetWait = room_SetWait;

		return ret;

	}
}