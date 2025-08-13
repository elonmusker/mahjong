package com.ddm.common.proto.c2s.iclass.qdmj;

import com.ddm.common.proto.c2s.iclass.BaseCreateRoomAbstract;

import java.util.ArrayList;

/**
 * 宁德麻将 接收客户端数据 创建房间
 *
 * @author Huaxing
 *
 */
public class CQDMJ_CreateRoom extends BaseCreateRoomAbstract {
	public static CQDMJ_CreateRoom make(int setCount, int playerNum,
			boolean isContinue, int paymentRoomCardType, int wanfa,
			ArrayList<Integer> kexuanwanfa, long clubID, long gameIndex,int createType) {
		CQDMJ_CreateRoom ret = new CQDMJ_CreateRoom();
		ret.playerNum = playerNum;
		ret.setCount = setCount;
		ret.clubID = clubID;
        ret.gameIndex = gameIndex;
		ret.isContinue = isContinue;
		ret.paymentRoomCardType = paymentRoomCardType;
		ret.wanfa = wanfa;
		ret.kexuanwanfa = kexuanwanfa;
		ret.createType = createType;
		return ret;

	}
}