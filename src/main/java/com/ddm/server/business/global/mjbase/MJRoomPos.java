package com.ddm.server.business.global.mjbase;

import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;


public class MJRoomPos<T> extends RoomPosDelegateAbstract<T>{


	public MJRoomPos(int posID, RoomDelegateAbstract<?> room) {
		super(posID, room);
		
		this.setPlayTheGame(true);
	}
}
