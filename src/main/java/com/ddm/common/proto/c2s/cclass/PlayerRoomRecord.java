package com.ddm.common.proto.c2s.cclass;

/**
 * 玩家房间战绩
 * @author Huaxing
 *
 */
public class PlayerRoomRecord {
	private long roomId;	//房间ID
    private int endTime;	//结束时间
    private int setCount;	//局数
    private int gameType;	//游戏类型
    private int playerNum;	//人数
    private String dataJsonRes;//总结果
    private String roomKey;	//房间号
    private int type;		//大类型 1、麻将，2、扑克
    private String playerList;//玩家列表
    private long clubID;//俱乐部ID



	public long getRoomId() {
		return this.roomId;
	}
	public void setRoomId(long roomId) {
		this.roomId = roomId;
	}
	public String getPlayerList() {
		return this.playerList;
	}
	public void setPlayerList(String playerList) {
		this.playerList = playerList;
	}
	public int getEndTime() {
		return this.endTime;
	}
	public void setEndTime(int endTime) {
		this.endTime = endTime;
	}
	public int getSetCount() {
		return this.setCount;
	}
	public void setSetCount(int setCount) {
		this.setCount = setCount;
	}
	public int getGameType() {
		return this.gameType;
	}
	public void setGameType(int gameType) {
		this.gameType = gameType;
	}
	public int getPlayerNum() {
		return this.playerNum;
	}
	public void setPlayerNum(int playerNum) {
		this.playerNum = playerNum;
	}
	public String getDataJsonRes() {
		return this.dataJsonRes;
	}
	public void setDataJsonRes(String dataJsonRes) {
		this.dataJsonRes = dataJsonRes;
	}
	public String getRoomKey() {
		return this.roomKey;
	}
	public void setRoomKey(String roomKey) {
		this.roomKey = roomKey;
	}
	public int getType() {
		return this.type;
	}
	public void setType(int type) {
		this.type = type;
	}
	/**
	 * @return clubID
	 */
	public long getClubID() {
		return this.clubID;
	}
	/**
	 * @param clubID 要设置的 clubID
	 */
	public void setClubID(long clubID) {
		this.clubID = clubID;
	}



}
