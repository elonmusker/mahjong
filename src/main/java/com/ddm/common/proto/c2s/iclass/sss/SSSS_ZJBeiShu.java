package com.ddm.common.proto.c2s.iclass.sss;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SSSS_ZJBeiShu extends BaseSendMsg {
	public long roomID;
	public int pos;
	public int beishu;

	public static SSSS_ZJBeiShu make(long roomID, int pos, int beishu) {
		SSSS_ZJBeiShu ret = new SSSS_ZJBeiShu();
		ret.roomID = roomID;
		ret.pos = pos;
		ret.beishu = beishu;
		return ret;

	}
}