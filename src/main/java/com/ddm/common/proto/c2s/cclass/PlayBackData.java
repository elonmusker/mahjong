package com.ddm.common.proto.c2s.cclass;

public class PlayBackData {
	private long roomID;
	private int setID;
	private int dPos;			//庄家
	private int count;
	private String roomKey;
	private int playBackCode;
	private int gameType;

	public PlayBackData(long roomID, int setID, int dPos, int count,
			String roomKey, int playBackCode,int gameType) {
		super();
		this.roomID = roomID;
		this.setID = setID;
		this.dPos = dPos;
		this.count = count;
		this.roomKey = roomKey;
		this.playBackCode = playBackCode;
		this.gameType = gameType;
	}
	public long getRoomID() {
		return this.roomID;
	}
	public void setRoomID(long roomID) {
		this.roomID = roomID;
	}
	public int getSetID() {
		return this.setID;
	}
	public void setSetID(int setID) {
		this.setID = setID;
	}
	public int getdPos() {
		return this.dPos;
	}
	public void setdPos(int dPos) {
		this.dPos = dPos;
	}
	public int getCount() {
		return this.count;
	}
	public void setCount(int count) {
		this.count = count;
	}
	public String getRoomKey() {
		return this.roomKey;
	}
	public void setRoomKey(String roomKey) {
		this.roomKey = roomKey;
	}
	public int getPlayBackCode() {
		return this.playBackCode;
	}
	public void setPlayBackCode(int playBackCode) {
		this.playBackCode = playBackCode;
	}
	public int getGameType() {
		return this.gameType;
	}
	public void setGameType(int gameType) {
		this.gameType = gameType;
	}



}
