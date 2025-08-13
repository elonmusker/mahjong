package com.ddm.common.proto.c2s.iclass.lymj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.lymj.LYMJRoom_SetRound;

/**
 * 三金倒和抢金的协议
 * @author Huaxing
 *
 */
public class SLYMJ_SQOpCard extends BaseSendMsg {
    public long roomID;	//房间号
    public LYMJRoom_SetRound room_SetWait;
    
    
    public static SLYMJ_SQOpCard make(long roomID, LYMJRoom_SetRound room_SetWait) {
    	SLYMJ_SQOpCard ret = new SLYMJ_SQOpCard();
        ret.roomID = roomID;
        ret.room_SetWait = room_SetWait;
        return ret;
    }
	
}
