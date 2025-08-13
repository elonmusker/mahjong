package com.ddm.common.proto.c2s.iclass.npgzmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SNPGZMJ_SetStart<T> extends BaseSendMsg {

	public long roomID;
	public T setInfo;

	public static <T> SNPGZMJ_SetStart make(long roomID, T setInfo) {
		SNPGZMJ_SetStart ret = new SNPGZMJ_SetStart();
		ret.roomID = roomID;
		ret.setInfo = setInfo;
		// 打印数组看看

		return ret;
	}
}