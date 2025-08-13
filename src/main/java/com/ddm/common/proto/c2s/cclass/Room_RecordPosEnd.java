package com.ddm.common.proto.c2s.cclass;


/**
 * 房间回合结束
 * @author Huaxing
 *
 */
public class Room_RecordPosEnd{
	public long roomID = 0;//房间ID
	public long pid = 0; //玩家ID
	public int setID = 0;//房间局数
	public String gameJson ="";//游戏json
	public int gameType = -1;//游戏类型
	public int point = 0; // 本局积分变更
	public String setEnd = "";//结算时间

}