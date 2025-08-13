package com.ddm.common.proto.c2s.cclass.basemj;

import com.ddm.common.cenum.mj.MJCEnum.HuType;

import java.util.ArrayList;
import java.util.List;

/**
 * 龙岩麻将 配置
 * @author Clark
 * @param <T>
 *
 */
	
	// 位置结束的信息
	public class BaseMJRoom_PosEnd<T>{
		public int pos = 0; //位置
		public HuType huType = HuType.NotHu; // 每个玩家的胡牌类型 0不胡 ；1自摸；2抢杠胡
		public int point = 0; // 本局积分变更
		public T endPoint;
		public List<Integer> shouCard = new ArrayList<>(); //
		public int handCard = 0; //
		public List<List<Integer>> publicCardList = new ArrayList<List<Integer>>();
		public List<Integer> huaList = new ArrayList<Integer>();
	}
	

