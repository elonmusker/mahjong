package com.ddm.server.business.global.pk.sss;

import com.ddm.common.proto.c2s.cclass.sss.SSSRoom_Record;
import com.ddm.server.business.global.room.base.RoomRecord;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;

/**
 * 房间记录
 * 
 * @author Huaxing
 *
 */
public class SSSRoomRecord extends RoomRecord {
	private SSSRoom_Record record = new SSSRoom_Record();
	private RoomDelegateAbstract<?> room;


	public SSSRoomRecord(RoomDelegateAbstract<?> room) {
		super(room);
		this.room = room;
		initRecord();
	}

	/**
	 * 初始房间记录
	 */
	public void initRecord() {
		record.roomID = bo.getId();
		record.endSec = bo.getEndTime();
		record.setCnt = bo.getSetCount();

		if (null != this.room){
			SSSRoomPosMgr<?> sssRoomPosMgr = (SSSRoomPosMgr<?>) this.room.getPosMgr();
			record.players = sssRoomPosMgr.getShortPlayerList();
		}
	}

	@SuppressWarnings({ "unchecked" })
	public <T> T getShortInfo() {
		return (T) record;
	}

}
