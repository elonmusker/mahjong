package com.ddm.server.business.global.pk.yglfl;

import com.ddm.common.proto.c2s.cclass.common.pocker.PKRoom_Record;
import com.ddm.server.business.global.room.base.RoomRecord;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;

/**
 *余干六副里 房间记录
 * @author zaf
 *
 */
public class YGLFLRoomRecord extends RoomRecord{
    private PKRoom_Record record = new PKRoom_Record();

    
    public YGLFLRoomRecord(RoomDelegateAbstract<?> room) {
		super(room);
		initRecord();
	}
    
	/**
	 * 初始房间记录
	 */
   public void initRecord(){
    	record.roomID = bo.getId();
    	record.endSec = bo.getEndTime();
    	record.setCnt = bo.getSetCount();

    }
   
    @SuppressWarnings({ "unchecked" })
	public <T> T getShortInfo(){
    	return (T) record;
    }
}
