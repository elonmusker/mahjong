package com.ddm.common.proto.c2s.iclass.xmmj;

import com.ddm.common.proto.c2s.iclass.BaseCreateRoomAbstract;

import java.util.ArrayList;

/**
 * 龙岩麻将
 * 接收客户端数据
 * 创建房间
 * @author Huaxing
 *
 */
public class CXMMJ_CreateRoom extends BaseCreateRoomAbstract {
	public int beishu = 0;
	public int dapai = 0;

    public static CXMMJ_CreateRoom make(int setCount, int playerNum
    		,boolean isContinue,long clubID, long gameIndex
    		, int paymentRoomCardType,int wanfa,ArrayList<Integer> kexuanwanfa
    		,int beishu,int dapai,int createType) {
    	CXMMJ_CreateRoom ret = new CXMMJ_CreateRoom();
        ret.playerNum = playerNum;
        ret.setCount = setCount;
        ret.isContinue = isContinue;
        ret.paymentRoomCardType = paymentRoomCardType;
        ret.wanfa = wanfa;
        ret.kexuanwanfa = kexuanwanfa;
        ret.beishu = beishu;
        ret.dapai = dapai;
        ret.clubID = clubID;
        ret.gameIndex = gameIndex;
        ret.createType = createType;
        return ret;


    }
}