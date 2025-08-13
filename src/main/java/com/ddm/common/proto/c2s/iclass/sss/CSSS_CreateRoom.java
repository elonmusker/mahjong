package com.ddm.common.proto.c2s.iclass.sss;

import com.ddm.common.proto.c2s.iclass.BaseCreateRoomAbstract;

import java.util.ArrayList;
import java.util.List;

/**
 * 十三水 接收客户端数据 创建房间
 *
 * @author Huaxing
 *
 */
public class CSSS_CreateRoom extends BaseCreateRoomAbstract {
	public int sign = 1;
	public int zhuangjiaguize;
	public List<Integer> huase = new ArrayList<Integer>();// 加色列表
	public int difen = 0;
	public int daqiang = 0;
	public boolean isKeptOutAfterStartGame;
	public static CSSS_CreateRoom make(int setCount, int playerNum,
			boolean isContinue,long clubID, long gameIndex,
			int paymentRoomCardType, int sign, ArrayList<Integer> kexuanwanfa, 
			int zhuangjiaguize, List<Integer> huase,int difen,
			int daqiang,boolean isKeptOutAfterStartGame,int createType) {
		CSSS_CreateRoom ret = new CSSS_CreateRoom();
		ret.playerNum = playerNum;
		ret.setCount = setCount;
		ret.isContinue = isContinue;
		ret.paymentRoomCardType = paymentRoomCardType;
		ret.sign = sign;
		ret.kexuanwanfa = kexuanwanfa;
		ret.zhuangjiaguize = zhuangjiaguize;
		ret.huase = huase;
		ret.difen = difen;
		ret.daqiang = daqiang;
		ret.isKeptOutAfterStartGame = isKeptOutAfterStartGame;
		ret.clubID = clubID;
        ret.gameIndex = gameIndex;
        ret.createType = createType;
		return ret;

	}
}