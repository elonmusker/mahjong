package com.ddm.common.proto.c2s.cclass.club;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.proto.c2s.cclass.BaseRoomConfigure;
import com.ddm.common.proto.c2s.cclass.club.Club_define.Club_CreateGameSetStatus;

/*
 * 创建房间配置
 * */
public class ClubCreateGameSet  {
	public BaseRoomConfigure bRoomConfigure;//游戏配置
	public int status = Club_CreateGameSetStatus.CLUB_CRATE_GAME_SET_STATUS_NOMARL.value();//当前设置状态 Club_CreateGameSetStatus
	public int roomCard = 0;//消耗房卡数
	protected int roomCount = 0;//创建的房间数
	public int createTime = 0;//房间创建时间


	public BaseRoomConfigure getbRoomConfigure() {
		return this.bRoomConfigure;
	}
	public void setbRoomConfigure(BaseRoomConfigure bRoomConfigure) {
		this.bRoomConfigure = bRoomConfigure;
	}
	public int getStatus() {
		return this.status;
	}
	public void setStatus(int status) {
		this.status = status;
	}
	public int getRoomCard() {
		return this.roomCard;
	}
	public void setRoomCard(int roomCard) {
		this.roomCard = roomCard;
	}

	public int getRoomCount() {
		return this.roomCount;
	}
	public void setRoomCount(int roomCount) {
		this.roomCount = roomCount;
	}

	public void addRoomCount() {
		this.roomCount ++;
	}

	public void subRoomCount() {
		this.roomCount = Math.max(0, this.roomCount-1);
	}

	public String getRoomKey(){
		return  this.bRoomConfigure.getRoomKey();
	}
	public void  setRoomKey(String roomKey){
		this.bRoomConfigure.setRoomKey(roomKey);
	}
	public GameType getGameType(){
		return this.bRoomConfigure.getGameType();
	}

	public long getGameIndex() {
		return this.bRoomConfigure.getGameIndex();
	}
	public void setGameIndex(long gameIndex) {
		this.bRoomConfigure.setGameIndex(gameIndex);
	}

	public ItemFlow getItemFlow(){
		return this.bRoomConfigure.getItemFlow();
	}

	public long getClubID() {
		return this.bRoomConfigure.getClubID();
	}

	@Override
	public String toString() {
		return "ClubCreateGameSet [bRoomConfigure=" + this.bRoomConfigure.toString() + ", status=" + this.status + ", roomCard=" + this.roomCard + ", roomCount=" + this.roomCount + "]";
	}
	public int getCreateTime() {
		return this.createTime;
	}
	public void setCreateTime(int createTime) {
		this.createTime = createTime;
	}
}
