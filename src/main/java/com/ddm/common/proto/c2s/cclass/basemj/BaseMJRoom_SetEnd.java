package com.ddm.common.proto.c2s.cclass.basemj;

import com.ddm.common.proto.c2s.cclass.basemj.BaseMJRoom_PosEnd;

import java.util.ArrayList;
import java.util.List;

/**
 * 红中麻将 配置
 * @author Clark
 *
 */

	
	// 一局结束的信息
	public class BaseMJRoom_SetEnd{
		public int endTime = 0;
		public int setId;
		public int dPos;
		public int jin;
		public int jin2;
		public List<BaseMJRoom_PosEnd> posHuList = new ArrayList<>(); // 每个玩家的结算
	}
	
