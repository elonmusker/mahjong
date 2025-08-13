package com.ddm.common.proto.c2s.iclass.pdk;

import com.ddm.common.proto.c2s.cclass.pdk.PDK_define.PDK_GameType;
import com.ddm.common.proto.c2s.iclass.BaseCreateRoomAbstract;

import java.util.ArrayList;

/**
 * 接收客户端数据
 * 创建房间
 * @author zaf
 *
 */

public class CPDK_CreateRoom extends BaseCreateRoomAbstract {
    public int 		cardNum = 2;				//手牌
    public int 		resultCalc = 0;				//分数结算
    public int  	sign = PDK_GameType.PDK_PDK.value();			//跑得快类型
    public int 		score = 0;					//上庄分数
    public int		maxAddDouble = 0;			//最大倍数上限

//    public CPDK_CreateRoom(){
//    	this.kexuanwanfa.add(0);
//    	this.kexuanwanfa.add(2);
//    	this.kexuanwanfa.add(9);
//    	this.kexuanwanfa.add(11);
//    	this.kexuanwanfa.add(15);
//    	this.kexuanwanfa.add(18);
//    }

    public static CPDK_CreateRoom make(int setCount,int paymentRoomCardType, int playerNum,
    		int cardNum, int resultCalc, int sign, int score,
    		ArrayList<Integer> kexuanwanfa, boolean isContinue,
    		long clubID, long gameIndex, int maxAddDouble,int createType) {
    	CPDK_CreateRoom ret = new CPDK_CreateRoom();
        ret.cardNum = cardNum;
        ret.setCount = setCount;
        ret.playerNum = playerNum;
        ret.paymentRoomCardType = paymentRoomCardType;
        ret.resultCalc = resultCalc;
        ret.maxAddDouble = maxAddDouble;
        ret.sign = sign;
        ret.score = score;
        ret.kexuanwanfa = kexuanwanfa;
        ret.isContinue = isContinue;
        ret.clubID = clubID;
        ret.gameIndex = gameIndex;
        ret.createType = createType;
        return ret;
    }
}
