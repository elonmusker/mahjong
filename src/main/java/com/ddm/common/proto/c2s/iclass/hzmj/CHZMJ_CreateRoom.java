package com.ddm.common.proto.c2s.iclass.hzmj;

import com.ddm.common.proto.c2s.iclass.BaseCreateRoomAbstract;

import java.util.ArrayList;

/**
 * 漳州麻将
 * 接收客户端数据
 * 创建房间
 * @author Huaxing
 *
 */
public class CHZMJ_CreateRoom extends BaseCreateRoomAbstract {
	public int zhuaMas =0;
    public static CHZMJ_CreateRoom make(int setCount, int playerNum,
    		boolean isContinue,int paymentRoomCardType,
    		int wanfa,ArrayList<Integer> kexuanwanfa,
    		int zhuaMas,long clubID, long gameIndex,int createType) {
    	CHZMJ_CreateRoom ret = new CHZMJ_CreateRoom();
        ret.playerNum = playerNum;
        ret.clubID = clubID;
        ret.gameIndex = gameIndex;
        ret.setCount = setCount;
        ret.isContinue = isContinue;
        ret.paymentRoomCardType = paymentRoomCardType;
        ret.wanfa = wanfa;
        ret.kexuanwanfa = kexuanwanfa;
        ret.zhuaMas = zhuaMas;
        ret.createType = createType;
        return ret;


    }
}