package com.ddm.common.proto.c2s.iclass.npgzmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SNPGZMJ_StartRound<T> extends BaseSendMsg {

	public long roomID;
	public T room_SetWait;

	public static <T> SNPGZMJ_StartRound make(long roomID, T room_SetWait) {
		SNPGZMJ_StartRound ret = new SNPGZMJ_StartRound();
		ret.roomID = roomID;
		ret.room_SetWait = room_SetWait;

		return ret;

	}
}