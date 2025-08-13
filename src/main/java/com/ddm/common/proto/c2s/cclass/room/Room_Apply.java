package com.ddm.common.proto.c2s.cclass.room;

import com.ddm.common.proto.c2s.cclass.Player.ShortPlayer;

/**
 * 房间 申请
 * @author Clark
 *
 */
public class Room_Apply {
	
	public long roomID = 0;
	public String roomName = "";
	public int applyID = 0; // 申请ID
	public ShortPlayer player; // 玩家基本信息
	public int cnt = 0; // 申请带入数额
	public int leftSec = 0; // 剩余处理时间
}
