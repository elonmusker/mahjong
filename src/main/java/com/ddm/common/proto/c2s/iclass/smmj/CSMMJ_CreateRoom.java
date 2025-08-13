package com.ddm.common.proto.c2s.iclass.smmj;

import com.ddm.common.proto.c2s.iclass.BaseCreateRoomAbstract;

import java.util.ArrayList;

/**
 * 接收客户端数据 创建房间
 *
 * @author Huaxing
 *
 */
public class CSMMJ_CreateRoom extends BaseCreateRoomAbstract {
	public int difen = 0;

	public static CSMMJ_CreateRoom make(int setCount, int playerNum,
			boolean isContinue,long clubID, long gameIndex, int paymentRoomCardType, int wanfa,
			ArrayList<Integer> kexuanwanfa, int difen,int createType) {
		CSMMJ_CreateRoom ret = new CSMMJ_CreateRoom();
		ret.playerNum = playerNum;
		ret.setCount = setCount;
		ret.isContinue = isContinue;
		ret.paymentRoomCardType = paymentRoomCardType;
		ret.wanfa = wanfa;
		ret.kexuanwanfa = kexuanwanfa;
		ret.difen = difen;
		ret.clubID = clubID;
        ret.gameIndex = gameIndex;
        ret.createType = createType;
		return ret;

	}
}