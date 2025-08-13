package com.ddm.common.proto.c2s.iclass.smmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.MJRoomEndResult;

public class SSMMJ_RoomEnd<T> extends BaseSendMsg {

	public T record;
	public MJRoomEndResult sRoomEndResult;

	public static <T> SSMMJ_RoomEnd make(T record,
			MJRoomEndResult sRoomEndResult) {
		SSMMJ_RoomEnd ret = new SSMMJ_RoomEnd();
		ret.record = record;
		ret.sRoomEndResult = sRoomEndResult;
		return ret;

	}
}