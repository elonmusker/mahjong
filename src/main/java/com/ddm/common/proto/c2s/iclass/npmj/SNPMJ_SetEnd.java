package com.ddm.common.proto.c2s.iclass.npmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SNPMJ_SetEnd<T> extends BaseSendMsg {

	public long roomID;
	public T setEnd;

	public static <T> SNPMJ_SetEnd make(long roomID, T setEnd) {
		SNPMJ_SetEnd ret = new SNPMJ_SetEnd();
		ret.roomID = roomID;
		ret.setEnd = setEnd;

		return ret;

	}
}