package com.ddm.common.proto.c2s.iclass.qdmj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class SQDMJ_StartRound<T> extends BaseSendMsg {

	public long roomID;
	public T room_SetWait;

	public static <T> SQDMJ_StartRound make(long roomID, T room_SetWait) {
		SQDMJ_StartRound ret = new SQDMJ_StartRound();
		ret.roomID = roomID;
		ret.room_SetWait = room_SetWait;

		return ret;

	}
}