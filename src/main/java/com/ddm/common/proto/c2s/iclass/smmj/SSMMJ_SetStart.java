package com.ddm.common.proto.c2s.iclass.smmj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class SSMMJ_SetStart<T> extends BaseSendMsg {

	public long roomID;
	public T setInfo;

	public static <T> SSMMJ_SetStart make(long roomID, T setInfo) {
		SSMMJ_SetStart ret = new SSMMJ_SetStart();
		ret.roomID = roomID;
		ret.setInfo = setInfo;
		// 打印数组看看

		return ret;
	}
}