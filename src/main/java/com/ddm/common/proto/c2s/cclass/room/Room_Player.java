package com.ddm.common.proto.c2s.cclass.room;

import com.ddm.common.proto.c2s.cclass.Player.ShortPlayer;


/**
 * 房间内玩家信息
 * @author Clark
 *
 */
public class Room_Player {
	
	public ShortPlayer player; // 玩家基本信息
	public int totalTake = 0; // 总代入
	public int point = 0; // 累计积分
	public int leftPoint = 0; // 剩余积分
}