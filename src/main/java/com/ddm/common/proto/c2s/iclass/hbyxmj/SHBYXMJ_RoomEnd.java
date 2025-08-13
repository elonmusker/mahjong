package com.ddm.common.proto.c2s.iclass.hbyxmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.MJRoomEndResult;

public class SHBYXMJ_RoomEnd<T> extends BaseSendMsg {

	public T record;
	public MJRoomEndResult sRoomEndResult;

	public static <T> SHBYXMJ_RoomEnd make(T record,
			MJRoomEndResult sRoomEndResult) {
		SHBYXMJ_RoomEnd ret = new SHBYXMJ_RoomEnd();
		ret.record = record;
		ret.sRoomEndResult = sRoomEndResult;
		return ret;

	}
}