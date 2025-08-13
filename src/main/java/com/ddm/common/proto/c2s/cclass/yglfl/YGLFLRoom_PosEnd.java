package com.ddm.common.proto.c2s.cclass.yglfl;

/**
 * 余干六副里 配置
 * @author zaf
 *
 */

// 位置结束的信息
public class YGLFLRoom_PosEnd{
	public int pos = 0; //位置
	public long pid = 0;//玩家pid
	public int point = 0; // 本局积分变更
	public int baseScore = 0;//加倍
	public int 			rootNumber;					//根数
	public int 			rewardScore;				//奖励分数
	public boolean 		isRed; 						//红方
}