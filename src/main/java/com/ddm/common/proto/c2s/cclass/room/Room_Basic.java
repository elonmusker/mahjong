package com.ddm.common.proto.c2s.cclass.room;


import com.ddm.common.cenum.CEnum.RoomState;

;

/**
 * 房间基本  配置
 * @author Clark
 *
 */
public class Room_Basic {
	
	public long roomID = 0; 
	public String roomKey = ""; 
	public String roomName = ""; 
	public RoomState state = RoomState.Init; // 房间状态
	public int startSec = 0; // 房间开始时间
	public int leftSec = 0; // 房间剩余时间
	public int leftPauseSec = 0; // 房间剩余暂停时间
	
	public int leftSetStart = 0; // 下局自动开始的剩余时间
	public boolean curIsCtlTake = false; // 当前是否控制带入
	public boolean isLockEnter = false; // 当前是否锁定进入
	public int setCnt = 0; // 当前牌局数
}
