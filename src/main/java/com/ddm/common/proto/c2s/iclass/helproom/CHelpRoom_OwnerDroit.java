package com.ddm.common.proto.c2s.iclass.helproom;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class CHelpRoom_OwnerDroit extends BaseSendMsg {
	public long roomId;//房间号
	public int posIdx;//玩家位置
	public int ownerDroit;//1：房主解散，2：房主踢人
	public static CHelpRoom_OwnerDroit make(long roomId,int posIdx,int ownerDroit) {
		CHelpRoom_OwnerDroit ret = new CHelpRoom_OwnerDroit();
		ret.roomId = roomId;
		ret.posIdx = posIdx;
		ret.ownerDroit = ownerDroit;
		return ret;

	}
}
