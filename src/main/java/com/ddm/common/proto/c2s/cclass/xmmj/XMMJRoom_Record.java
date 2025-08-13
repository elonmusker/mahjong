package com.ddm.common.proto.c2s.cclass.xmmj;

import com.ddm.common.proto.c2s.cclass.Player.ShortPlayer;

import java.util.ArrayList;
import java.util.List;

/**
 * 龙岩麻将 房间记录
 * @author Clark
 *
 */
	
	// 房间玩家信息
	public class XMMJRoom_Record{
		public long roomID;
		public int endSec;
		public int setCnt;
		public List<ShortPlayer> players = new ArrayList<>(); // 玩家信息
		public List<Integer> point = new ArrayList<>(); // 积分变化 
		public List<Integer> fastCnt = new ArrayList<>(); // 闪电数量
		public List<Integer> huCnt = new ArrayList<>(); // 胡牌次数
	}
