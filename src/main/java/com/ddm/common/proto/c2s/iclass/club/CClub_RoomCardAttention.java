package com.ddm.common.proto.c2s.iclass.club;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 *加入俱乐部
 * @author zaf
 *
 */
public class CClub_RoomCardAttention extends BaseSendMsg {

	public long clubID;//俱乐部编号
	public int roomCardAttention;//房卡提醒数量

    public static CClub_RoomCardAttention make(long clubID, int roomCardAttention) {
        CClub_RoomCardAttention ret = new CClub_RoomCardAttention();
        ret.clubID = clubID;
        ret.roomCardAttention = roomCardAttention;
        return ret;
    }
}