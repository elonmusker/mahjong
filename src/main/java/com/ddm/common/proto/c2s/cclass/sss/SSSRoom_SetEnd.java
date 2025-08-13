package com.ddm.common.proto.c2s.cclass.sss;

import java.util.ArrayList;
import java.util.List;

/**
 * 红中麻将 配置
 * @author Clark
 *
 */

	
	// 一局结束的信息
	public class SSSRoom_SetEnd{
		public int endTime = 0;
		public List<SSSRoom_PosEnd> posHuList = new ArrayList<>(); // 每个玩家的结算
	}
	
