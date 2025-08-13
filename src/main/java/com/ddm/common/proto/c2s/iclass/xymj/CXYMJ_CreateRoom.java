package com.ddm.common.proto.c2s.iclass.xymj;

import com.ddm.common.proto.c2s.iclass.BaseCreateRoomAbstract;

import java.util.ArrayList;

/**
 * 莆田麻将
 * 接收客户端数据
 * 创建房间
 * @author Huaxing
 *
 */
public class CXYMJ_CreateRoom extends BaseCreateRoomAbstract {
	public int difen = 0;
	public int ziMoFen = 0;
	public int fangGangFen = 0;

    public static CXYMJ_CreateRoom make(int setCount, int playerNum,boolean isContinue,
    		long clubID, long gameIndex, int paymentRoomCardType,int wanfa,
    		ArrayList<Integer> kexuanwanfa,int difen,
    		int ziMoFen,int fangGangFen,int createType) {
    	CXYMJ_CreateRoom ret = new CXYMJ_CreateRoom();
        ret.playerNum = playerNum;
        ret.setCount = setCount;
        ret.isContinue = isContinue;
        ret.paymentRoomCardType = paymentRoomCardType;
        ret.wanfa = wanfa;
        ret.kexuanwanfa = kexuanwanfa;
        ret.difen = difen;
        ret.ziMoFen = ziMoFen;
        ret.fangGangFen = fangGangFen;
        ret.clubID = clubID;
        ret.gameIndex = gameIndex;
        ret.createType = createType;
        return ret;


    }
}