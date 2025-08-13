package com.ddm.common.proto.c2s.iclass.npmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.MJRoomEndResult;

public class SNPMJ_RoomEnd<T> extends BaseSendMsg {

	public T record;
	public MJRoomEndResult sRoomEndResult;

	public static <T> SNPMJ_RoomEnd make(T record,
			MJRoomEndResult sRoomEndResult) {
		SNPMJ_RoomEnd ret = new SNPMJ_RoomEnd();
		ret.record = record;
		ret.sRoomEndResult = sRoomEndResult;
		return ret;

	}
}