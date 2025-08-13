package com.ddm.common.proto.c2s.iclass.npgzmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.MJRoomEndResult;

public class SNPGZMJ_RoomEnd<T> extends BaseSendMsg {

	public T record;
	public MJRoomEndResult sRoomEndResult;

	public static <T> SNPGZMJ_RoomEnd make(T record,
			MJRoomEndResult sRoomEndResult) {
		SNPGZMJ_RoomEnd ret = new SNPGZMJ_RoomEnd();
		ret.record = record;
		ret.sRoomEndResult = sRoomEndResult;
		return ret;

	}
}