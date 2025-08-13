package com.ddm.common.proto.c2s.iclass.npgzmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SNPGZMJ_SetStartYa<T> extends BaseSendMsg {
	public long roomID;
	public static <T> SNPGZMJ_SetStartYa make(long roomID) {
		SNPGZMJ_SetStartYa ret = new SNPGZMJ_SetStartYa();
		ret.roomID = roomID;
		return ret;
	}
}