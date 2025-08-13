package com.ddm.common.proto.c2s.cclass;

import java.util.ArrayList;
import java.util.List;

/**
 * 检查玩家游戏状态
 * @author Huaxing
 *
 */
public class PlayerContinue {
	private long roomID = 0L;
	private List<Long> playerIds = new ArrayList<Long>();
	private boolean isContinue = false;
	private String roomKey = "";
	
	
	public void cleanPlayerContinue() {
		this.roomID = 0L;
		this.playerIds.clear();
		this.isContinue = false;
		this.roomKey = "";
	}
	
	
	public String getRoomKey() {
		return roomKey;
	}
	public void setRoomKey(String roomKey) {
		this.roomKey = roomKey;
	}
	public long getRoomID() {
		return roomID;
	}
	public void setRoomID(long roomID) {
		if (this.roomID == roomID)
			return;
		this.roomID = roomID;
		this.isContinue = false;
	}
	
	public boolean isContinue() {
		return isContinue;
	}
	public void setContinue(boolean isContinue) {
		this.isContinue = isContinue;
	}
	
	public void cleanContinue () {
		this.isContinue = false;
	}
	
	public List<Long> getPlayerIds() {
		return playerIds;
	}
	public void setPlayerIds(List<Long> playerIds) {
		if (null == playerIds || playerIds.size() <= 0)
			return;
		this.playerIds = playerIds;
	}
	
	
}
