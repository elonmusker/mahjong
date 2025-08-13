package com.ddm.common.proto.c2s.iclass.nn;

import com.ddm.common.proto.c2s.iclass.BaseCreateRoomAbstract;

import java.util.List;

/**
 * 牛牛
 * 接收客户端数据
 * 创建房间
 * @author zaf
 *
 */

public class CNN_CreateRoom extends BaseCreateRoomAbstract {
    public int 		endPoints; 					//底分			//是否平分房卡
    public int 		fanbeiguize = 0;  			//翻倍规则
    public List<Integer> teshupaixing;		//特殊牌型
    public int 	    isXianJiaTuiZhu;			//闲家推注
    public boolean 	isKeptOutAfterStartGame;	//游戏开始后禁止进入
    public boolean  isProhibitToRubCard;		//禁止搓牌
    public int 		score;						//上庄分数
    public int 		maxNum;						//最大倍数
    public int  	sign;				//牛牛类型

    public static CNN_CreateRoom make(int endPoints, int setCount,boolean isContinue,long clubID, long gameIndex, int paymentRoomCardType, int fanbeiguize,List<Integer> teshupaixing,
    		int isXianJiaTuiZhu, boolean isKeptOutAfterStartGame, boolean isProhibitToRubCard,
    		int score,int maxNum, int sign,int createType) {
    	CNN_CreateRoom ret = new CNN_CreateRoom();
        ret.endPoints = endPoints;
        ret.clubID = clubID;
        ret.gameIndex = gameIndex;
        ret.setCount = setCount;
        ret.isContinue = isContinue;
        ret.paymentRoomCardType = paymentRoomCardType;
        ret.fanbeiguize = fanbeiguize;
        ret.teshupaixing = teshupaixing;
        ret.isXianJiaTuiZhu = isXianJiaTuiZhu;
        ret.isKeptOutAfterStartGame = isKeptOutAfterStartGame;
        ret.isProhibitToRubCard = isProhibitToRubCard;
        ret.score = score;
        ret.maxNum = maxNum;
        ret.sign = sign;
        ret.createType = createType;
        return ret;
    }
}
