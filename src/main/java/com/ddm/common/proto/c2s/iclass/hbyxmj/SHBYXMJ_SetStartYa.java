package com.ddm.common.proto.c2s.iclass.hbyxmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SHBYXMJ_SetStartYa<T> extends BaseSendMsg {
	public long roomID;
	public static <T> SHBYXMJ_SetStartYa make(long roomID) {
		SHBYXMJ_SetStartYa ret = new SHBYXMJ_SetStartYa();
		ret.roomID = roomID;
		return ret;
	}
}