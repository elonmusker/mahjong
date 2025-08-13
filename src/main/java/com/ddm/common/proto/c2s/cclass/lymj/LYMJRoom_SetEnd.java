package com.ddm.common.proto.c2s.cclass.lymj;

import com.ddm.common.proto.c2s.cclass.lymj.LYMJRoom_PosEnd;

import java.util.ArrayList;
import java.util.List;

/**
 * 红中麻将 配置
 * @author Clark
 *
 */

	
	// 一局结束的信息
	public class LYMJRoom_SetEnd{
		public int endTime = 0;
		public int setId;
		public int dPos = -1;
		public int jin = 0; // 金
		public int jin2 = 0;//金2
		public List<LYMJRoom_PosEnd> posHuList = new ArrayList<>(); // 每个玩家的结算
	}
	
