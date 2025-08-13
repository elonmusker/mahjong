package com.ddm.common.proto.c2s.iclass.smmj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class SSMMJ_StartRound<T> extends BaseSendMsg {

	public long roomID;
	public T room_SetWait;

	public static <T> SSMMJ_StartRound make(long roomID, T room_SetWait) {
		SSMMJ_StartRound ret = new SSMMJ_StartRound();
		ret.roomID = roomID;
		ret.room_SetWait = room_SetWait;

		return ret;

	}
}