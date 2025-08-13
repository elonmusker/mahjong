package com.ddm.common.proto.c2s.iclass.hbyxmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SHBYXMJ_SetEnd<T> extends BaseSendMsg {

	public long roomID;
	public T setEnd;

	public static <T> SHBYXMJ_SetEnd make(long roomID, T setEnd) {
		SHBYXMJ_SetEnd ret = new SHBYXMJ_SetEnd();
		ret.roomID = roomID;
		ret.setEnd = setEnd;

		return ret;

	}
}