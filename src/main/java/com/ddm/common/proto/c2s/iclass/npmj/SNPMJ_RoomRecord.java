package com.ddm.common.proto.c2s.iclass.npmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;

public class SNPMJ_RoomRecord<T> extends BaseSendMsg {

	public List<T> records;

	public static <T> SNPMJ_RoomRecord make(List<T> records) {
		SNPMJ_RoomRecord ret = new SNPMJ_RoomRecord();
		ret.records = records;

		return ret;

	}
}