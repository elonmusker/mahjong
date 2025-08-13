package com.ddm.common.proto.c2s.iclass.npmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SNPMJ_SetStart<T> extends BaseSendMsg {

	public long roomID;
	public T setInfo;

	public static <T> SNPMJ_SetStart make(long roomID, T setInfo) {
		SNPMJ_SetStart ret = new SNPMJ_SetStart();
		ret.roomID = roomID;
		ret.setInfo = setInfo;
		// 打印数组看看

		return ret;
	}
}