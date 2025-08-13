package com.ddm.common.proto.c2s.iclass.helproom;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class CHelpRoom_GetList extends BaseSendMsg {
	public int type;//1:代开房列表，2:代开房记录
	public static CHelpRoom_GetList make(int type) {
		CHelpRoom_GetList ret = new CHelpRoom_GetList();
		ret.type = type;
		return ret;

	}
}
