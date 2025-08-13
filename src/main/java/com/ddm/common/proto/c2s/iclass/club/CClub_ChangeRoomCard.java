package com.ddm.common.proto.c2s.iclass.club;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 *加入俱乐部
 * @author zaf
 *
 */
public class CClub_ChangeRoomCard extends BaseSendMsg {

	public long clubID;//俱乐部编号
	public int cardCount;//房卡数量

    public static CClub_ChangeRoomCard make(long clubID, int cardCount) {
        CClub_ChangeRoomCard ret = new CClub_ChangeRoomCard();
        ret.clubID = clubID;
        ret.cardCount = cardCount;
        return ret;
    }
}