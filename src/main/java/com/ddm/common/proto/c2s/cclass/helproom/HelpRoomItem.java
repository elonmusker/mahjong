package com.ddm.common.proto.c2s.cclass.helproom;


import com.ddm.common.cenum.CEnum.RoomState;

;

public class HelpRoomItem {
	// 房间Id
	private long roomId;
	// 房间号
	private String roomKey;
	// 人数
	private int playerNum;
	// 游戏类型
	private int gameType;
	// 游戏配置
	private String dataJsonCfg;
	// 玩家列表
	private String playerList;
	// 房间状态
	private RoomState roomState;
	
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
	public int getPlayerNum() {
		return playerNum;
	}
	public void setPlayerNum(int playerNum) {
		this.playerNum = playerNum;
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
	public String getPlayerList() {
		return playerList;
	}
	public void setPlayerList(String playerList) {
		this.playerList = playerList;
	}
	public RoomState getRoomState() {
		return roomState;
	}
	public void setRoomState(RoomState roomState) {
		this.roomState = roomState;
	}
	
	
}
