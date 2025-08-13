package com.ddm.common.proto.c2s.iclass.ygmj;

import com.ddm.common.proto.c2s.iclass.BaseCreateRoomAbstract;

import java.util.ArrayList;

/**
 * 余干麻将
 * 接收客户端数据
 * 创建房间
 * @author Huaxing
 *
 */
public class CYGMJ_CreateRoom extends BaseCreateRoomAbstract {
	public int difen = 0;
    public static CYGMJ_CreateRoom make(int setCount, int playerNum,boolean isContinue,int createType,long clubID, long gameIndex, int paymentRoomCardType,int wanfa,ArrayList<Integer> kexuanwanfa,int difen) {
    	CYGMJ_CreateRoom ret = new CYGMJ_CreateRoom();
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