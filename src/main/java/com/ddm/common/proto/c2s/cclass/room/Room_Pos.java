package com.ddm.common.proto.c2s.cclass.room;

/**
 * 房间座位信息
 * @author Clark
 *
 */
public class Room_Pos {

	public int posID = 0; // 作为ID
	public long pid = 0; // 账号
	public boolean isLeaving = false; // 是否留作离桌状态
	public boolean isWaitingTakeIn = false; // 是否在申请带入
	public int waitTakeInLeftSec = 90; // 申请带入的剩余时间
	public boolean isReady = false; // 是否已经准备
}
