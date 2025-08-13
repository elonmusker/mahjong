package com.ddm.common.proto.c2s.cclass.helproom;

public class HelpRoomRecordItem {
	// 房间Id
	private long roomId;
	// 房间号
	private String roomKey;
	// 局数
	private int setCount;
	// 游戏类型
	private int gameType;
	// 游戏配置
	private String dataJsonCfg;
	// 游戏结果
	private String dataJsonRes;
	// 结束时间
	private int endTime;
	// 玩家列表
	private String playerList;
	
	public long getRoomId() {
		return roomId;
	}
	public void setRoomId(long roomId) {
		this.roomId = roomId;
	}
	public String getRoomKey() {
		return roomKey;
	}
	public void setRoomKey(String roomKey) {
		this.roomKey = roomKey;
	}
	public int getSetCount() {
		return setCount;
	}
	public void setSetCount(int setCount) {
		this.setCount = setCount;
	}
	public int getGameType() {
		return gameType;
	}
	public void setGameType(int gameType) {
		this.gameType = gameType;
	}
	public String getDataJsonCfg() {
		return dataJsonCfg;
	}
	public void setDataJsonCfg(String dataJsonCfg) {
		this.dataJsonCfg = dataJsonCfg;
	}
	public String getDataJsonRes() {
		return dataJsonRes;
	}
	public void setDataJsonRes(String dataJsonRes) {
		this.dataJsonRes = dataJsonRes;
	}
	public int getEndTime() {
		return endTime;
	}
	public void setEndTime(int endTime) {
		this.endTime = endTime;
	}
	public String getPlayerList() {
		return playerList;
	}
	public void setPlayerList(String playerList) {
		this.playerList = playerList;
	}
	
	
}
