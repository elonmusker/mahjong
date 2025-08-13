package com.ddm.common.proto.c2s.iclass.hbyxmj;

import com.ddm.common.proto.c2s.iclass.BaseCreateRoomAbstract;

import java.util.ArrayList;

/**
 * 宁德麻将 接收客户端数据 创建房间
 *
 * @author Huaxing
 *
 */
public class CHBYXMJ_CreateRoom extends BaseCreateRoomAbstract {
	public int diFen = 0;
	public int fengDing = 0;

	public static CHBYXMJ_CreateRoom make(int setCount, int playerNum,
			boolean isContinue, int paymentRoomCardType, int wanfa,
			ArrayList<Integer> kexuanwanfa, int diFen,int fengDing,long clubID, long gameIndex,int createType) {
		CHBYXMJ_CreateRoom ret = new CHBYXMJ_CreateRoom();
		ret.playerNum = playerNum;
		ret.setCount = setCount;
		ret.clubID = clubID;
        ret.gameIndex = gameIndex;
		ret.isContinue = isContinue;
		ret.paymentRoomCardType = paymentRoomCardType;
		ret.wanfa = wanfa;
		ret.kexuanwanfa = kexuanwanfa;
		ret.diFen = diFen;
		ret.fengDing = fengDing;
		ret.createType = createType;
		return ret;

	}
}