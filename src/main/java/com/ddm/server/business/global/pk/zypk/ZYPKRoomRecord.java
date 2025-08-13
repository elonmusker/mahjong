package com.ddm.server.business.global.pk.zypk;

import com.ddm.common.proto.c2s.cclass.zypk.ZYPKRoom_Record;
import com.ddm.server.business.global.room.base.RoomRecord;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;

/**
 * 房间记录
 * 
 * @author Huaxing
 *
 */
public class ZYPKRoomRecord extends RoomRecord {
	private ZYPKRoom_Record record = new ZYPKRoom_Record();
	@SuppressWarnings("unused")
	private RoomDelegateAbstract<?> room;


	public ZYPKRoomRecord(RoomDelegateAbstract<?> room) {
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
	}

	@SuppressWarnings({ "unchecked" })
	public <T> T getShortInfo() {
		return (T) record;
	}

}
