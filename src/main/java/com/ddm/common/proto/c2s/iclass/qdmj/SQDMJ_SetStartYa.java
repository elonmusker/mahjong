package com.ddm.common.proto.c2s.iclass.qdmj;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
public class SQDMJ_SetStartYa<T> extends BaseSendMsg {
	public long roomID;
	public static <T> SQDMJ_SetStartYa make(long roomID) {
		SQDMJ_SetStartYa ret = new SQDMJ_SetStartYa();
		ret.roomID = roomID;
		return ret;
	}
}