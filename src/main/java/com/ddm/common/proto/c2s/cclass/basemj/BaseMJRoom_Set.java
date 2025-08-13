package com.ddm.common.proto.c2s.cclass.basemj;



import com.ddm.common.cenum.CEnum.SetState;

import java.util.ArrayList;
import java.util.List;

/**
 * 红中麻将 配置
 * @author Clark
 * @param <T>
 *
 */
	// 一局信息
	public class BaseMJRoom_Set<T>{
		public int setID = 0;
		public int dPos = 0; // 庄家位置
		public List<Integer> saizi = new ArrayList<>();
		public int startPaiPos = 0; // 开始拿牌的位置
		public int startPaiDun = 0; // 开始拿牌的蹲位
		public int leftMa = 0; // 留码
		public int jin = 0; // 金
		public int jin2 = 0;//金2
		public int lastShotTime = 0;
		public int setCurrentTime;
		public T roomSetCfg;
		
		public List<Integer> seePosList = new ArrayList<Integer>();
		//=================
		public int normalMoCnt = 0; // 普通摸牌数量
		public int gangMoCnt = 0; // 杠后摸牌数量
		public int waitReciveCard = 0; //最近一个出牌，等待被人操作接手的CardID， 用于箭头标识
		// 每个玩家的牌面
		public List<BaseMJSet_Pos> setPosList = new ArrayList<>();
		public SetState state = SetState.Init; // 当前局状态 Init；Wait；End； Playing不需要信息
		
		// 如果是等待状态： waiting；
		public BaseMJRoom_SetRound setRound = new BaseMJRoom_SetRound(); //当前等待信息  Wait
		public BaseMJRoom_SetEnd setEnd = new BaseMJRoom_SetEnd(); //结束状态
	}
