package com.ddm.common.proto.c2s.cclass.lymj;



import com.ddm.common.cenum.mj.MJCEnum.HuType;

import java.util.ArrayList;
import java.util.List;

/**
 * 龙岩麻将 配置
 * @author Clark
 *
 */
	
	// 位置结束的信息
	public class LYMJRoom_PosEnd{
		public int pos = 0; //位置
		public HuType huType = HuType.NotHu; // 每个玩家的胡牌类型 0不胡 ；1自摸；2抢杠胡
		public int point = 0; // 本局积分变更
		public int huaGangPoint = 0;//花杠
		public int gangPoint = 0;//杠
		public int jieGangPoint = 0;
		public int huaPoint = 0;//花
		public int fenBingPoint = 0;//分饼
		public int huPoint = 0;//胡
		public int flashCnt = 0; // 本局获得闪电卷
		public int dianGangPoint = 0;
		public List<Integer> shouCard = new ArrayList<>(); //
		public int handCard = 0; //
		public List<List<Integer>> publicCardList = new ArrayList<List<Integer>>();
		public List<Integer> huaList = new ArrayList<Integer>();
	}
	

