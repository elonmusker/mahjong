package com.ddm.common.proto.c2s.cclass.sg;

import com.ddm.common.proto.c2s.cclass.sg.SGRoom_PosEnd;

import java.util.ArrayList;
import java.util.List;

/**
 * 牛牛 配置
 * @author Clark
 *
 */

	
// 一局结束的信息
public class SGRoom_SetEnd{
	public int endTime = 0;
	public List<SGRoom_PosEnd> posResultList = new ArrayList<>(); // 每个玩家的结算
}
	
