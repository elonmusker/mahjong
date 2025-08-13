package com.ddm.common.proto.c2s.iclass.hbyxmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;

public class SHBYXMJ_RoomRecord<T> extends BaseSendMsg {

	public List<T> records;

	public static <T> SHBYXMJ_RoomRecord make(List<T> records) {
		SHBYXMJ_RoomRecord ret = new SHBYXMJ_RoomRecord();
		ret.records = records;

		return ret;

	}
}