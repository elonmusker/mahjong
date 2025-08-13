package com.ddm.common.proto.c2s.cclass.yglfl;

import java.util.ArrayList;
import java.util.List;

/**
 * 一局中每个位置信息
 * @author zaf
 *
 */
public class YGLFLRoomSet_Pos {

	public int 			posID = 0; 					// 座号ID
	public long 		pid = 0; 					// 账号
	public List<Byte> 	cardList = new ArrayList<>();	//牌
	public int 			score = 0;					//捉的分数
	public int 			point;						//总分数
	public int 			baseScore;					//基础分
	public int 			rootNumber;					//根数
	public int 			rewardScore;				//奖励分数
	public boolean 		isRed; 						//红方
	public YGLFLRoomSet_Pos(int posID, long pid, List<Byte> cardList, int score,  int point, int baseScore, int rootNumber, int rewardScore, boolean isRed) {
		super();
		this.posID = posID;
		this.pid = pid;
		this.isRed = isRed;
		this.cardList = cardList;
		this.score = score;
		this.point = point;
		this.baseScore = baseScore;
		this.rootNumber = rootNumber;
		this.rewardScore = rewardScore;
	}

	public YGLFLRoomSet_Pos() {
	}

}
