package com.ddm.common.proto.c2s.iclass.npgzmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SNPGZMJ_YaZhu extends BaseSendMsg {
	public long roomID;
	public int pos;
	public static SNPGZMJ_YaZhu make(long roomID,int pos) {
		SNPGZMJ_YaZhu ret = new SNPGZMJ_YaZhu();
		ret.roomID = roomID;
		ret.pos = pos;
		return ret;
	}
}