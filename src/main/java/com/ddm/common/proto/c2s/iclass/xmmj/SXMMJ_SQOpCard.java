package com.ddm.common.proto.c2s.iclass.xmmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.xmmj.XMMJRoom_SetRound;

/**
 * 三金倒和抢金的协议
 * @author Huaxing
 *
 */
public class SXMMJ_SQOpCard extends BaseSendMsg {
    public long roomID;	//房间号
    public XMMJRoom_SetRound room_SetWait;
    
    
    public static SXMMJ_SQOpCard make(long roomID, XMMJRoom_SetRound room_SetWait) {
    	SXMMJ_SQOpCard ret = new SXMMJ_SQOpCard();
        ret.roomID = roomID;
        ret.room_SetWait = room_SetWait;
        return ret;
    }
	
}
