package com.ddm.server.business.global.pk.zypk;

import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosMgrDelegateAbstract;

import java.util.ArrayList;

public class ZYPKRoomPosMgr<T> extends RoomPosMgrDelegateAbstract<T>{

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public ZYPKRoomPosMgr(RoomDelegateAbstract<?> room) {
		super(room);
		for (int i = 0; i < playerNum; i++) {
			posList.add(new ZYPKRoomPos(i, room));
		}
	}

	//获取玩过这个游戏的人数
	public int getPlayTheGameNum(){
		int count = 0;
		for (RoomPosDelegateAbstract<?> roomPosDelegateAbstract : posList) {
			ZYPKRoomPos<?> roomPos = (ZYPKRoomPos<?>) roomPosDelegateAbstract;
			if(roomPos.isPlayTheGame())
				count++;
		}
		return count;
	}
	
	
	//获取牌的位置
	public int checkCard(Byte card){
		int pos = -1;
		for (RoomPosDelegateAbstract<?> roomPosDelegateAbstract : posList) {
			ZYPKRoomPos<?> roomPos = (ZYPKRoomPos<?>) roomPosDelegateAbstract;
			if(roomPos.checkCard(card)){
				pos = roomPos.posID;
				break;
			}
		}
		return pos;
	}
	
//	//获取牌的位置 -- 检查手上是否有过某张牌
//	public int checkCardHasFocus(Byte card){
//		int pos = -1;
//		for (RoomPosDelegateAbstract<?> roomPosDelegateAbstract : posList) {
//			PDKRoomPos<?> roomPos = (PDKRoomPos<?>) roomPosDelegateAbstract;
//			if(roomPos.checkCardHasFocus(card)){
//				pos = roomPos.posID;
//				break;
//			}
//		}
//		return pos;
//	}
	
	/**
	 * 获取所有玩家的牌
	 * @param <T>
	 */
	@SuppressWarnings("unchecked")
	public  ArrayList<ArrayList<Byte>> getAllPlayBackNotify(){
		ArrayList<ArrayList<Byte>> cardList = new ArrayList<ArrayList<Byte>>();
		for (RoomPosDelegateAbstract<?> roomPosDelegateAbstract : posList) {
			ZYPKRoomPos<?> roomPos = (ZYPKRoomPos<?>) roomPosDelegateAbstract;
			cardList.add((ArrayList<Byte>) roomPos.getPrivateCards().clone());
		}
		return cardList;
	}
}
