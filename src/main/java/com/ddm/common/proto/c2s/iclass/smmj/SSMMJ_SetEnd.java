package com.ddm.common.proto.c2s.iclass.smmj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class SSMMJ_SetEnd<T> extends BaseSendMsg {

	public long roomID;
	public T setEnd;

	public static <T> SSMMJ_SetEnd make(long roomID, T setEnd) {
		SSMMJ_SetEnd ret = new SSMMJ_SetEnd();
		ret.roomID = roomID;
		ret.setEnd = setEnd;

		return ret;

	}
}