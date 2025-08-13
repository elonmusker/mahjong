package com.ddm.server.business.global.pk.zjh;

import com.ddm.common.cenum.PrizeType;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosMgrDelegateAbstract;

public class ZJHRoomPosMgr<T> extends RoomPosMgrDelegateAbstract<T>{

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public ZJHRoomPosMgr(RoomDelegateAbstract<?> room) {
		super(room);
		for (int i = 0; i < playerNum; i++) {
			posList.add(new ZJHRoomPos(i, room));
		}
	}

	//获取玩过这个游戏的人数
	public int getPlayTheGameNum(){
		int count = 0;
		for (RoomPosDelegateAbstract<?> roomPosDelegateAbstract : posList) {
			ZJHRoomPos<?> roomPos = (ZJHRoomPos<?>) roomPosDelegateAbstract;
			if(roomPos.isPlayTheGame())
				count++;
		}
		return count;
	}
	
//	//底分模式中每个人加上底分
//	public void addEndPoint(){
//		return;
////		ZJHRoom<?> zjhRoom = (ZJHRoom<?>) this.room;
////		if(zjhRoom.cfg.difen <= 0) return;
////		for (int i = 0; i < playerNum; i++) {
////			ZJHRoomPos<?> roomPos = (ZJHRoomPos<?>) this.posList.get(i);
////			roomPos.point = zjhRoom.getConfigMgr().getEndPointList().get( zjhRoom.cfg.difen);
////		}
//	}
	
	//底分模式中每个人加上底分
	public void subEndPoint(){
		ZJHRoom<?> zjhRoom = (ZJHRoom<?>) this.room;
		if(zjhRoom.cfg.difen <= 0) return;
		for (int i = 0; i < playerNum; i++) {
			ZJHRoomPos<?> roomPos = (ZJHRoomPos<?>) this.posList.get(i);
			roomPos.point -= zjhRoom.getConfigMgr().getEndPointList().get( zjhRoom.cfg.difen);
		}
	}
	
	//底分模式中每个人加上底分
	public void addGold(){
		if(PrizeType.Gold != this.room.getPrizeType()) return;
		for (int i = 0; i < playerNum; i++) {
			ZJHRoomPos<?> roomPos = (ZJHRoomPos<?>) this.posList.get(i);
			roomPos.setGold();
		}
	}
	
	//底分模式中每个人加上底分
	public void subGold(){
		if(PrizeType.Gold != this.room.getPrizeType()) return;
		for (int i = 0; i < playerNum; i++) {
			ZJHRoomPos<?> roomPos = (ZJHRoomPos<?>) this.posList.get(i);
			roomPos.subGold();
		}
	}
}
