package com.ddm.common.proto.c2s.iclass.qdmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.MJRoomEndResult;

public class SQDMJ_RoomEnd<T> extends BaseSendMsg {

	public T record;
	public MJRoomEndResult sRoomEndResult;

	public static <T> SQDMJ_RoomEnd make(T record,
			MJRoomEndResult sRoomEndResult) {
		SQDMJ_RoomEnd ret = new SQDMJ_RoomEnd();
		ret.record = record;
		ret.sRoomEndResult = sRoomEndResult;
		return ret;

	}
}