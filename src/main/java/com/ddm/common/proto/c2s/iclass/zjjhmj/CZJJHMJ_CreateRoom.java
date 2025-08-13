package com.ddm.common.proto.c2s.iclass.zjjhmj;

import com.ddm.common.proto.c2s.iclass.BaseCreateRoomAbstract;

import java.util.ArrayList;

/**
 * 浙江金华麻将
 * 接收客户端数据
 * 创建房间
 * @author Huaxing
 *
 */
public class CZJJHMJ_CreateRoom extends BaseCreateRoomAbstract {
	public int difen = 0;
    public static CZJJHMJ_CreateRoom make(int setCount, int playerNum,boolean isContinue,int createType,long clubID, long gameIndex, int paymentRoomCardType,int wanfa,ArrayList<Integer> kexuanwanfa,int difen) {
    	CZJJHMJ_CreateRoom ret = new CZJJHMJ_CreateRoom();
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