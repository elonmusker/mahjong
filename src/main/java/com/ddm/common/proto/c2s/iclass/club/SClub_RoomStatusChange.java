package com.ddm.common.proto.c2s.iclass.club;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.club.ClubRoomInfo;

/**
 * 获取俱乐部房间状态改变
 * @author zaf
 *
 */
public class SClub_RoomStatusChange extends BaseSendMsg {

	public ClubRoomInfo clubRoomInfo;

    public static SClub_RoomStatusChange make(ClubRoomInfo clubRoomInfo) {
        SClub_RoomStatusChange ret = new SClub_RoomStatusChange();
        ret.clubRoomInfo = clubRoomInfo;
        return ret;
    }
}