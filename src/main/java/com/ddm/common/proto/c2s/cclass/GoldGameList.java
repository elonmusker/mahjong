package com.ddm.common.proto.c2s.cclass;

public class GoldGameList {
	private int id;//ID
	private int playerNum;//玩家人数
	
	public GoldGameList() {
		super();
	}
	public GoldGameList(int id, int playerNum) {
		super();
		this.id = id;
		this.playerNum = playerNum;
	}
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public int getPlayerNum() {
		return playerNum;
	}
	public void setPlayerNum(int playerNum) {
		this.playerNum = playerNum;
	}
	
	
}
