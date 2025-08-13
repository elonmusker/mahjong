package com.ddm.common.proto.c2s.iclass.npgzmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class CNPGZMJ_YaMa extends BaseSendMsg {
	public long roomID;
	public int posIndex;
	public int yaMa;

	public static CNPGZMJ_YaMa make(long roomID, int posIndex, int yaMa) {
		CNPGZMJ_YaMa ret = new CNPGZMJ_YaMa();
		ret.roomID = roomID;
		ret.posIndex = posIndex;
		ret.yaMa = yaMa;
		return ret;
	}
}