package com.ddm.common.proto.c2s.cclass;


import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.ItemFlow;

public class BaseEnterRoom   {
	protected int 		posID = -1; 		//位置
	protected String 	roomKey;			//房间key
	protected GameType 	gameType;			//类型
	protected ItemFlow 	itemFlow;			//创建房间类型

	public int getPosID() {
		return this.posID;
	}
	public void setPosID(int posID) {
		this.posID = posID;
	}
	public String getRoomKey() {
		return this.roomKey;
	}
	public void setRoomKey(String roomKey) {
		this.roomKey = roomKey;
	}
	public GameType getGameType() {
		return this.gameType;
	}
	public void setGameType(GameType gameType) {
		this.gameType = gameType;
	}
	public ItemFlow getItemFlow() {
		return this.itemFlow;
	}
	public void setItemFlow(ItemFlow itemFlow) {
		this.itemFlow = itemFlow;
	}
}
