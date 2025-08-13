package com.ddm.server.business.global.pk.sg;

import com.ddm.common.proto.c2s.cclass.common.pocker.PKRoom_Record;
import com.ddm.server.business.global.room.base.RoomRecord;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;

/**
 * 房间记录
 * @author zaf
 *
 */
public class SGRoomRecord extends RoomRecord{
    private PKRoom_Record record = new PKRoom_Record();

    
    public SGRoomRecord(RoomDelegateAbstract<?> room) {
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
