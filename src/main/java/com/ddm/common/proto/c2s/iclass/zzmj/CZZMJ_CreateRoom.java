package com.ddm.common.proto.c2s.iclass.zzmj;

import com.ddm.common.proto.c2s.iclass.BaseCreateRoomAbstract;

import java.util.ArrayList;

/**
 * 漳州麻将
 * 接收客户端数据
 * 创建房间
 * @author Huaxing
 *
 */
public class CZZMJ_CreateRoom extends BaseCreateRoomAbstract {
	public int difen = 0;
    public static CZZMJ_CreateRoom make(int setCount, int playerNum,boolean isContinue,long clubID, long gameIndex,int paymentRoomCardType,int wanfa,ArrayList<Integer> kexuanwanfa,int difen,int createType) {
    	CZZMJ_CreateRoom ret = new CZZMJ_CreateRoom();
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