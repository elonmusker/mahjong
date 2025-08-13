package com.ddm.common.proto.c2s.iclass.club;

import com.ddm.common.proto.c2s.cclass.BaseRoom_Pos;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 获取俱乐部房间里面玩家信息改变
 * @author zaf
 *
 */
public class SClub_RoomPlayerChange extends BaseSendMsg {


	public long 		roomID;				//房间ID
	public long 		clubID ;			//俱乐部ID
	public String		roomKey;			//房间roomkey
	public BaseRoom_Pos pos;				//玩家信息


    public static SClub_RoomPlayerChange make(long clubID, long  roomID,String roomKey, BaseRoom_Pos pos) {
        SClub_RoomPlayerChange ret = new SClub_RoomPlayerChange();
        ret.roomID = roomID;
        ret.clubID = clubID;
        ret.roomKey = roomKey;
        ret.pos = pos;
        return ret;
    }
}