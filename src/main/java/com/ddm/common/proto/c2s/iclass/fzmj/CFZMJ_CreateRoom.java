package com.ddm.common.proto.c2s.iclass.fzmj;

import com.ddm.common.proto.c2s.iclass.BaseCreateRoomAbstract;

import java.util.ArrayList;

/**
 * 龙岩麻将
 * 接收客户端数据
 * 创建房间
 * @author Huaxing
 *
 */
public class CFZMJ_CreateRoom extends BaseCreateRoomAbstract {
	public int difen = 0;
    public static CFZMJ_CreateRoom make(int setCount, int playerNum,boolean isContinue,
    		int paymentRoomCardType,int wanfa,ArrayList<Integer> kexuanwanfa,
    		int difen,long clubID, long gameIndex,int createType) {
    	CFZMJ_CreateRoom ret = new CFZMJ_CreateRoom();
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