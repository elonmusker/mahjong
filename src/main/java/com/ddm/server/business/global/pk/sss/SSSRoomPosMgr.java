package com.ddm.server.business.global.pk.sss;

import com.ddm.common.proto.c2s.cclass.BaseRoom_Pos;
import com.ddm.common.proto.c2s.cclass.Player.ShortPlayer;
import com.ddm.common.proto.c2s.cclass.common.pocker.PKRoom_RecordPosInfo;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosMgrDelegateAbstract;

import java.util.ArrayList;
import java.util.List;

public class SSSRoomPosMgr<T> extends RoomPosMgrDelegateAbstract<T> {

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public SSSRoomPosMgr(RoomDelegateAbstract<?> room) {
		super(room);
		for (int i = 0; i < playerNum; i++) {
			posList.add(new SSSRoomPos(i, room));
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
	public List<SSSRoomPos> getAllSSSRoomPosList () {
		List<SSSRoomPos> sssRoomPoss = new ArrayList<SSSRoomPos>();
		for (RoomPosDelegateAbstract<?> pos : this.posList) {
			if (null == pos)
				continue;
			if (pos.pid <= 0)
				continue;
			sssRoomPoss.add((SSSRoomPos<?>) pos);
		}
		
		return sssRoomPoss;
	}
	
	
	@SuppressWarnings("rawtypes")
	public int getPlayerNum() {
		int count = 0;
		for (int i = 0; i < playerNum ;i++) {
			SSSRoomPos sPos = (SSSRoomPos) posList.get(i);
			if (null == sPos)
				continue;
			if (!sPos.isPlayTheGame())
				continue;
			count++;
		}
		return count;
	}

	
	/**
	 * 十三水 清除牌序的状态
	 */
	public void clearCardReady() {
		for (int i = 0; i < playerNum; i++) {
			SSSRoomPos<?> pos = (SSSRoomPos<?>) posList.get(i);
			pos.clearCardReady();
		}
	}

	/**
	 * 十三水 全部人是否已经摆好牌了。
	 */
	public boolean isAllCardReady() {
		boolean ret = true;
		for (int i = 0; i < playerNum; i++) {
			SSSRoomPos<?> pos = (SSSRoomPos<?>) posList.get(i);
			if (null == pos) {
				continue;
			}
			if (pos.pid <= 0) {
				continue;
			}
			if (!pos.isPlayTheGame()) {
				continue;
			}
			if (!pos.isCardReady()) {
				ret = false;
				break;
			}
		}
		return ret;
	}
	
	public List<BaseRoom_Pos> getNotify_PosList() {
		List<BaseRoom_Pos> ret = new ArrayList<>();
		for (int i = 0 ;i < playerNum;i++) {
			SSSRoomPos<?> pos = (SSSRoomPos<?>) posList.get(i);
			if (null == pos)
				continue;
			BaseRoom_Pos tmPos = pos.getNotify_PosInfo();
			ret.add(tmPos);
		}

		return ret;
	}

	
	public List<ShortPlayer> getShortPlayerList () {
		PKRoom_RecordPosInfo countRecord  = null;
		List<ShortPlayer> ret = new ArrayList<>();
		for (RoomPosDelegateAbstract<?> pos : this.posList) {
			SSSRoomPos<?> sssPos = (SSSRoomPos<?>) pos; 
			if (null == sssPos)
				continue;
			if (!sssPos.isPlayTheGame())
				continue;
			countRecord = (PKRoom_RecordPosInfo) sssPos.getResults();
			if (null == countRecord)
				continue;
		
			ShortPlayer rPlayerPos = pos.getShortPlayer();
			if (null != rPlayerPos)
				ret.add(rPlayerPos);
		}
		return ret;
	}	
	
}
