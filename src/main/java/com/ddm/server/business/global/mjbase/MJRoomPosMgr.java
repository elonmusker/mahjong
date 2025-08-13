package com.ddm.server.business.global.mjbase;

import com.ddm.common.proto.c2s.cclass.BaseRoom_Pos;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosMgrDelegateAbstract;

import java.util.ArrayList;
import java.util.List;

public class MJRoomPosMgr<T> extends RoomPosMgrDelegateAbstract<T> {

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public MJRoomPosMgr(RoomDelegateAbstract<?> room) {
		super(room);
		for (int i = 0; i < playerNum; i++) {
			posList.add(new MJRoomPos(i, room));
		}
	}

	/**
	 * 全部准备
	 * 
	 * @param <T>
	 * 
	 * @return
	 */
	public boolean isSSSAllReady() {
		boolean ret = true;
		int count = 0;
		for (RoomPosDelegateAbstract<?> pos : this.posList) {
			if (pos.pid <= 0)
				continue;
			if (!pos.isReady) {
				ret = false;
				break;
			}
			count++;
		}
		
		if (count >= 2 && ret) {
			return true;
		} else {
			return false;
		}
	}
	
	public int getAllPlayerNum() {
		int count = 0;
		for (RoomPosDelegateAbstract<?> pos : this.posList) {
			if (pos.pid <= 0)
				continue;
			count++;
		}
		return count;
	}

	
	@SuppressWarnings("rawtypes")
	public int getPlayerNum() {
		int count = 0;
		for (int i = 0; i < playerNum ;i++) {
			MJRoomPos sPos = (MJRoomPos) posList.get(i);
			if (null == sPos)
				continue;
			if (!sPos.isPlayTheGame())
				continue;
			count++;
		}
		return count;
	}

	

	
	public List<BaseRoom_Pos> getNotify_PosList() {
		List<BaseRoom_Pos> ret = new ArrayList<>();
		for (int i = 0 ;i < playerNum;i++) {
			MJRoomPos<?> pos = (MJRoomPos<?>) posList.get(i);
			if (null == pos)
				continue;
			BaseRoom_Pos tmPos = pos.getNotify_PosInfo();
			ret.add(tmPos);
		}

		return ret;
	}

}
