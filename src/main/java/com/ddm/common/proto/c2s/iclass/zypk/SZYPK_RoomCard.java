package com.ddm.common.proto.c2s.iclass.zypk;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPK_define.Deductions_RoomCard;

/**
 * 自由扑克
 * @author huaxing
 *
 */

public class SZYPK_RoomCard extends BaseSendMsg {
	public long roomID;
    public Deductions_RoomCard deductionsRoomCard;
    
    public static SZYPK_RoomCard make(long roomID,Deductions_RoomCard deductionsRoomCard) {
    	SZYPK_RoomCard ret = new SZYPK_RoomCard();
        ret.roomID = roomID;
        ret.deductionsRoomCard = deductionsRoomCard;
        return ret;
    }
}
