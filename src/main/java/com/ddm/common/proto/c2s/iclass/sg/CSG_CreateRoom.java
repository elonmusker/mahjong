package com.ddm.common.proto.c2s.iclass.sg;

import com.ddm.common.proto.c2s.iclass.BaseCreateRoomAbstract;

/**
 * 牛牛
 * 接收客户端数据
 * 创建房间
 * @author zaf
 *
 */

public class CSG_CreateRoom extends BaseCreateRoomAbstract {
	public int 		endPoints; 					//底分
    public int 		fanbeiguize = 0;  			//翻倍规则
    public int	 	isXianJiaTuiZhu;			//闲家推注
    public boolean 	isKeptOutAfterStartGame;	//游戏开始后禁止进入
    public int 		score;						//上庄分数
    public int 		maxNum;						//最大倍数
    public int  	sign;				//牛牛类型

    public static CSG_CreateRoom make(int endPoints, int setCount,boolean isContinue,long clubID, long gameIndex,int paymentRoomCardType, int fanbeiguize,
    		int isXianJiaTuiZhu, boolean isKeptOutAfterStartGame,  int score,int maxNum, int sign,int createType) {
    	CSG_CreateRoom ret = new CSG_CreateRoom();
        ret.endPoints = endPoints;
        ret.setCount = setCount;
        ret.isContinue = isContinue;
        ret.paymentRoomCardType = paymentRoomCardType;
        ret.fanbeiguize = fanbeiguize;
        ret.isXianJiaTuiZhu = isXianJiaTuiZhu;
        ret.isKeptOutAfterStartGame = isKeptOutAfterStartGame;
        ret.score = score;
        ret.maxNum = maxNum;
        ret.clubID = clubID;
        ret.gameIndex = gameIndex;
        ret.sign = sign;
        ret.createType = createType;
        return ret;
    }
}
