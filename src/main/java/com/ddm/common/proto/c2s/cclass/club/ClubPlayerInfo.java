package com.ddm.common.proto.c2s.cclass.club;

import com.ddm.common.proto.c2s.cclass.Player.ShortPlayer;

/*
 * 俱乐部玩家信息
 * */
public class ClubPlayerInfo {
	public ShortPlayer shortPlayer;
	public int isminister;//是否是管理,不是为null,是为1，2为创建者
	public int status;//状态
	public int time;

	public ClubPlayerInfo(ShortPlayer shortPlayer, int status, int isminister, int time) {
		this.shortPlayer = shortPlayer;
		this.status = status;
		this.isminister = isminister;
		this.time = time;
	}
}
