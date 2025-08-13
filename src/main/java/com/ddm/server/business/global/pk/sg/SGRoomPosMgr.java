package com.ddm.server.business.global.pk.sg;

import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosMgrDelegateAbstract;

public class SGRoomPosMgr<T> extends RoomPosMgrDelegateAbstract<T>{

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public SGRoomPosMgr(RoomDelegateAbstract<?> room) {
		super(room);
		for (int i = 0; i < playerNum; i++) {
			posList.add(new SGRoomPos(i, room));
		}
	}

	//获取玩过这个游戏的人数
	public int getPlayTheGameNum(){
		int count = 0;
		for (RoomPosDelegateAbstract<?> roomPosDelegateAbstract : posList) {
			SGRoomPos<?> roomPos = (SGRoomPos<?>) roomPosDelegateAbstract;
			if(roomPos.isPlayTheGame())
				count++;
		}
		return count;
	}
	
}
