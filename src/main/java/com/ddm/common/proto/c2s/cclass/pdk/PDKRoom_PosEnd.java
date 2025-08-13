package com.ddm.common.proto.c2s.cclass.pdk;

import java.util.ArrayList;

/**
 * 跑得快 配置
 * @author zaf
 *
 */

// 位置结束的信息
public class PDKRoom_PosEnd{
	public int pos = 0; //位置
	public long pid = 0;//玩家pid
	public int point = 0; // 本局积分变更
	public int addDouble = 0;//加倍
	public ArrayList<Integer> surplusCardList = new ArrayList<Integer>();		//剩余牌数
}