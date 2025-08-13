package com.ddm.common.proto.c2s.cclass.nn;

import java.util.ArrayList;
import java.util.List;

/**
 * 牛牛 配置
 * @author Clark
 *
 */

	
// 一局结束的信息
public class NNRoom_SetEnd{
	public int endTime = 0;
	public List<NNRoom_PosEnd> posResultList = new ArrayList<>(); // 每个玩家的结算
}
	
