package com.ddm.server.business.global.room;

import com.ddm.server.business.global.room.base.RoomPos;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosMgrDelegateAbstract;

/**
 * 红中麻将 房间内每个位置信息
 * 
 * @author Clark
 *
 */

public class RoomPosMgr<T> extends RoomPosMgrDelegateAbstract<T>{



	@SuppressWarnings({ "unchecked", "rawtypes" })
	public RoomPosMgr(RoomDelegateAbstract<?> room) {
		super(room);

		for (int i = 0; i < playerNum; i++) {
			posList.add(new RoomPos(i, room));
		}
	}

	

	
}
