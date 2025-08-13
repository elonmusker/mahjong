package com.ddm.common.proto.c2s.iclass.npgzmj;

import com.ddm.common.proto.c2s.iclass.BaseCreateRoomAbstract;

import java.util.ArrayList;

/**
 * 宁德麻将 接收客户端数据 创建房间
 *
 * @author Huaxing
 *
 */
public class CNPGZMJ_CreateRoom extends BaseCreateRoomAbstract {
	public int zhaMa = 0;

	public static CNPGZMJ_CreateRoom make(int setCount, int playerNum,
			boolean isContinue,long clubID, long gameIndex, int paymentRoomCardType, int wanfa,
			ArrayList<Integer> kexuanwanfa,int zhaMa,int createType) {
		CNPGZMJ_CreateRoom ret = new CNPGZMJ_CreateRoom();
		ret.playerNum = playerNum;
		ret.setCount = setCount;
		ret.isContinue = isContinue;
		ret.paymentRoomCardType = paymentRoomCardType;
		ret.wanfa = wanfa;
		ret.kexuanwanfa = kexuanwanfa;
		ret.zhaMa = zhaMa;
		ret.clubID = clubID;
        ret.gameIndex = gameIndex;
        ret.createType = createType;
		return ret;

	}
}