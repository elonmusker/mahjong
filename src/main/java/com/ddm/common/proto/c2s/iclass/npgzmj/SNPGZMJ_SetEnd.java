package com.ddm.common.proto.c2s.iclass.npgzmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SNPGZMJ_SetEnd<T> extends BaseSendMsg {

	public long roomID;
	public T setEnd;

	public static <T> SNPGZMJ_SetEnd make(long roomID, T setEnd) {
		SNPGZMJ_SetEnd ret = new SNPGZMJ_SetEnd();
		ret.roomID = roomID;
		ret.setEnd = setEnd;

		return ret;

	}
}