package com.ddm.common.proto.c2s.iclass.smmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;

public class SSMMJ_RoomRecord<T> extends BaseSendMsg {

	public List<T> records;

	public static <T> SSMMJ_RoomRecord make(List<T> records) {
		SSMMJ_RoomRecord ret = new SSMMJ_RoomRecord();
		ret.records = records;

		return ret;

	}
}