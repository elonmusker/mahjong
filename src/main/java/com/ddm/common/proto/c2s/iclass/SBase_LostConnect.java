package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SBase_LostConnect extends BaseSendMsg {
	public long roomID;
	public long pid;
	public boolean isLostConnect;// T 离线,F 连接
	public GameType gameType;

	public static SBase_LostConnect make(long roomID, long pid, boolean isLostConnect, GameType gameType) {
		SBase_LostConnect ret = new SBase_LostConnect();
		ret.roomID = roomID;
		ret.pid = pid;
		ret.isLostConnect = isLostConnect;
		ret.gameType = gameType;
		return ret;

	}
}