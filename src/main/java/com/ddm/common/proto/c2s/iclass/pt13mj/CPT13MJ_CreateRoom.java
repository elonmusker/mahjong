package com.ddm.common.proto.c2s.iclass.pt13mj;

import com.ddm.common.proto.c2s.iclass.BaseCreateRoomAbstract;

import java.util.ArrayList;

/**
 * 莆田麻将
 * 接收客户端数据
 * 创建房间
 * @author Huaxing
 *
 */
public class CPT13MJ_CreateRoom extends BaseCreateRoomAbstract {
    public static CPT13MJ_CreateRoom make(int setCount, int playerNum,
    		boolean isContinue,long clubID, long gameIndex, 
    		int paymentRoomCardType,int wanfa,ArrayList<Integer> kexuanwanfa,int createType) {
    	CPT13MJ_CreateRoom ret = new CPT13MJ_CreateRoom();
        ret.playerNum = playerNum;
        ret.setCount = setCount;
        ret.isContinue = isContinue;
        ret.paymentRoomCardType = paymentRoomCardType;
        ret.wanfa = wanfa;
        ret.kexuanwanfa = kexuanwanfa;
        ret.clubID = clubID;
        ret.gameIndex = gameIndex;
        ret.createType = createType;
        return ret;


    }
}