package com.ddm.common.proto.c2s.iclass.npgzmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;

public class SNPGZMJ_RoomRecord<T> extends BaseSendMsg {

	public List<T> records;

	public static <T> SNPGZMJ_RoomRecord make(List<T> records) {
		SNPGZMJ_RoomRecord ret = new SNPGZMJ_RoomRecord();
		ret.records = records;

		return ret;

	}
}