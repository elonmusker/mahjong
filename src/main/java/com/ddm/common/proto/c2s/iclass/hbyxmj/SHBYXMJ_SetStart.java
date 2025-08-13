package com.ddm.common.proto.c2s.iclass.hbyxmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SHBYXMJ_SetStart<T> extends BaseSendMsg {

	public long roomID;
	public T setInfo;

	public static <T> SHBYXMJ_SetStart make(long roomID, T setInfo) {
		SHBYXMJ_SetStart ret = new SHBYXMJ_SetStart();
		ret.roomID = roomID;
		ret.setInfo = setInfo;
		// 打印数组看看

		return ret;
	}
}