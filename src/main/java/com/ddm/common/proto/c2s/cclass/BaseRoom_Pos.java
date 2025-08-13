package com.ddm.common.proto.c2s.cclass;

public class BaseRoom_Pos {
	public int pos;// 位置
	public long pid;// ID
	public long accountID;//accountID
	public String name;// 名称
	public String headImageUrl;// 头像
	public int sex;// 性别
	public boolean isLostConnect;// 离线状态
	public boolean roomReady; // 房间准备开始游戏
	public boolean gameReady; // 继续游戏准备
	public boolean trusteeship;// 游戏托管状态
	public boolean isCardReady;// 已经准备好牌序
	public boolean isPlaying;//游戏旁观状态
	public int point; // 积分
	public int gold;//金币
	public String playerIP;// 玩家IP
}
