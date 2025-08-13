package com.ddm.common.proto.c2s.cclass.zjh;

import com.ddm.common.proto.c2s.cclass.zjh.ZJHRoomSet_Pos;

import java.util.ArrayList;
import java.util.List;

/**
 * 牛牛 配置
 * @author Clark
 *
 */

	
// 一局结束的信息
public class ZJHRoom_SetEnd{
	public int endTime = 0;
	public List<ZJHRoomSet_Pos> posResultList = new ArrayList<>(); // 每个玩家的结算
}
	
