package com.ddm.common.proto.c2s.cclass.club;

import java.util.ArrayList;

/*
 * 俱乐部信息
 * */
public class ClubInfo {
	public long id; //俱乐部ID
	public int clubsign;//随机的俱乐部标识ID
	public String name;//俱乐部名称
	public String minister;//俱乐部管理员玩家ID(可多个,ID用逗号隔开)
	public int status;//1为正常,2为已解散
	public String notice;//俱乐部公告
	public String have_youxi;//俱乐部可配游戏种类
	public int maxplayernum ;//俱乐部玩家上限人数
	public int roomcard;//俱乐部房卡数量
	public int roomcardattention;//俱乐部房卡提醒限度
	public String creattime;//创建时间
	public String distime;//解散时间
	public ArrayList<ClubPlayerInfo> players;
}
