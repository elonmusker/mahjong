package com.ddm.common.proto.c2s.iclass.club;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 获取俱乐部房间局数变化
 * @author zaf
 *
 */
public class SClub_RoomSetChange extends BaseSendMsg {

	public long 		clubID;				//俱乐部ID
	public long 		roomID;				//房间ID
	public String 		roomKey;			//房间key
	public int			setID;				//当前第几局

    public static SClub_RoomSetChange make(long clubID, long roomID, String roomKey, int setID) {
        SClub_RoomSetChange ret = new SClub_RoomSetChange();
        ret.clubID = clubID;
        ret.roomID = roomID;
        ret.setID = setID;
        ret.roomKey = roomKey;
        return ret;
    }
}