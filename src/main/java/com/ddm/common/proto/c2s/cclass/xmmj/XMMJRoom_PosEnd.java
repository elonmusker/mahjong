package com.ddm.common.proto.c2s.cclass.xmmj;

import com.ddm.common.cenum.mj.MJCEnum.HuType;

import java.util.ArrayList;
import java.util.List;

/**
 * 龙岩麻将 配置
 * @author Clark
 *
 */
	
	// 位置结束的信息
	public class XMMJRoom_PosEnd{
		public int pos = 0; //位置
		public HuType huType = HuType.NotHu; // 每个玩家的胡牌类型 0不胡 ；1自摸；2抢杠胡
		public int point = 0; // 本局积分变更
		public int huaPoint = 0;
		public int jinPoint = 0;
		public int kePoint = 0;
		public int pengPoint = 0;
		public int gangPoint = 0;
		public int anGangPoint = 0;
		public int difen = 0;
		
		
		public int flashCnt = 0; // 本局获得闪电卷
		public List<Integer> shouCard = new ArrayList<>(); //
		public List<Integer> huaList = new ArrayList<Integer>();
		public int handCard = 0; //
		public List<List<Integer>> publicCardList = new ArrayList<List<Integer>>();

	}
	

