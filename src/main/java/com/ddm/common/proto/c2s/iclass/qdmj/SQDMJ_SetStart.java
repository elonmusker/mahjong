package com.ddm.common.proto.c2s.iclass.qdmj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class SQDMJ_SetStart<T> extends BaseSendMsg {

	public long roomID;
	public T setInfo;

	public static <T> SQDMJ_SetStart make(long roomID, T setInfo) {
		SQDMJ_SetStart ret = new SQDMJ_SetStart();
		ret.roomID = roomID;
		ret.setInfo = setInfo;
		// 打印数组看看

		return ret;
	}
}