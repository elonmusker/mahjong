package com.ddm.common.proto.c2s.iclass.lymj;

import com.ddm.common.proto.c2s.iclass.BaseCreateRoomAbstract;

import java.util.ArrayList;

/**
 * 龙岩麻将
 * 接收客户端数据
 * 创建房间
 * @author Huaxing
 *
 */
public class CLYMJ_CreateRoom extends BaseCreateRoomAbstract {

	public int beishu;

    public static CLYMJ_CreateRoom make(int setCount, int playerNum,boolean isContinue,
    		long clubID, long gameIndex, int paymentRoomCardType,
    		int wanfa,int beishu,ArrayList<Integer> kexuanwanfa,int createType) {
    	CLYMJ_CreateRoom ret = new CLYMJ_CreateRoom();
        ret.playerNum = playerNum;
        ret.setCount = setCount;
        ret.isContinue = isContinue;
        ret.paymentRoomCardType = paymentRoomCardType;
        ret.wanfa = wanfa;
        ret.beishu = beishu;
        ret.clubID = clubID;
        ret.gameIndex = gameIndex;
        ret.kexuanwanfa = kexuanwanfa;
        ret.createType = createType;
        return ret;


    }
}