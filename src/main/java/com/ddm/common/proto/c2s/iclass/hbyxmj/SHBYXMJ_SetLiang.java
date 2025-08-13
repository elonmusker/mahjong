package com.ddm.common.proto.c2s.iclass.hbyxmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SHBYXMJ_SetLiang extends BaseSendMsg {
	public long roomID;
	public static SHBYXMJ_SetLiang make(long roomID) {
		SHBYXMJ_SetLiang ret = new SHBYXMJ_SetLiang();
		ret.roomID = roomID;
		return ret;
	}
}