package com.ddm.server.business.global.entity;

public class GoldKey {
	private String key;
	private int playerNum;
	
	
	public GoldKey(String key, int playerNum) {
		super();
		this.key = key;
		this.playerNum = playerNum;
	}
	
	public GoldKey() {
		super();
	}
	
	public String getKey() {
		return key;
	}
	public void setKey(String key) {
		this.key = key;
	}
	public int getPlayerNum() {
		return playerNum;
	}
	public void setPlayerNum(int playerNum) {
		this.playerNum = playerNum;
	}
	
	
}
