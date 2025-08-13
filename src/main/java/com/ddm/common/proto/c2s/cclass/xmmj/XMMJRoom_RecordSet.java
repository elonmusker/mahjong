package com.ddm.common.proto.c2s.cclass.xmmj;

import com.ddm.common.proto.c2s.cclass.Player.ShortPlayer;

import java.util.ArrayList;
import java.util.List;

/**
 * 红中麻将 房间记录
 * @author Clark
 *
 */
	
	// 房间玩家信息
	public class XMMJRoom_RecordSet{
		public long roomID;
		public long keyID;
		public int endSec;
		public int setID;
		public List<ShortPlayer> players = new ArrayList<>(); // 玩家信息
		public List<Integer> point = new ArrayList<>(); // 累计积分 
		public List<Integer> setPoint = new ArrayList<>(); // 局获得积分 
	}
