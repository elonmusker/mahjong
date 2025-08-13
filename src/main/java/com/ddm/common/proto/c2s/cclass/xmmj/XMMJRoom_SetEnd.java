package com.ddm.common.proto.c2s.cclass.xmmj;

import com.ddm.common.proto.c2s.cclass.xmmj.XMMJRoom_PosEnd;

import java.util.ArrayList;
import java.util.List;

/**
 * 红中麻将 配置
 * @author Clark
 *
 */

	
	// 一局结束的信息
	public class XMMJRoom_SetEnd{
		public int endTime = 0;
		public int dPos = -1;
		public int jin = 0; // 金
		public List<XMMJRoom_PosEnd> posHuList = new ArrayList<>(); // 每个玩家的结算
	}
	
