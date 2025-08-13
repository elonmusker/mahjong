package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class S1101_GetRoomID extends BaseSendMsg {

	public long roomID;
	public GameType gameType;
	public int practiceId;

	public static S1101_GetRoomID make(long roomID, GameType gameType, int practiceId) {
		S1101_GetRoomID ret = new S1101_GetRoomID();
		ret.roomID = roomID;
		ret.gameType = gameType;
		ret.practiceId = practiceId;
		return ret;

	}
}