package com.ddm.common.proto.c2s.cclass.pdk;

import com.ddm.common.proto.c2s.cclass.pdk.PDKRoom_PosEnd;

import java.util.ArrayList;
import java.util.List;

/**
 * 跑得快 配置
 * @author Clark
 *
 */


// 一局结束的信息
public class PDKRoom_SetEnd{
	public int endTime = 0;
	public List<Integer> 	roomDoubleList = new ArrayList<>();			//房间倍数
	public List<PDKRoom_PosEnd> posResultList = new ArrayList<>(); // 每个玩家的结算
}

