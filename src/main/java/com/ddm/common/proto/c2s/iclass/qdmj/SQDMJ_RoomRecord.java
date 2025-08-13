package com.ddm.common.proto.c2s.iclass.qdmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;
public class SQDMJ_RoomRecord<T> extends BaseSendMsg {

	public List<T> records;

	public static <T> SQDMJ_RoomRecord make(List<T> records) {
		SQDMJ_RoomRecord ret = new SQDMJ_RoomRecord();
		ret.records = records;

		return ret;

	}
}