package com.ddm.common.proto.c2s.iclass.namj;

import com.ddm.common.proto.c2s.iclass.BaseCreateRoomAbstract;

import java.util.ArrayList;

/**
 * 龙岩麻将
 * 接收客户端数据
 * 创建房间
 * @author Huaxing
 *
 */
public class CNAMJ_CreateRoom extends BaseCreateRoomAbstract {
//	public int wanfa = 0;//是否放胡 1:放胡单赔，0:放胡全赔
	public int difen = 0;
    public static CNAMJ_CreateRoom make(int setCount, int playerNum,
    		boolean isContinue,long clubID, long gameIndex,
    		int paymentRoomCardType,int wanfa,ArrayList<Integer> kexuanwanfa,int difen,int createType) {
    	CNAMJ_CreateRoom ret = new CNAMJ_CreateRoom();
        ret.playerNum = playerNum;
        ret.setCount = setCount;
        ret.clubID = clubID;
        ret.gameIndex = gameIndex;
        ret.isContinue = isContinue;
        ret.paymentRoomCardType = paymentRoomCardType;
        ret.wanfa = wanfa;
        ret.kexuanwanfa = kexuanwanfa;
        ret.difen = difen;
        ret.createType = createType;
        return ret;


    }
}