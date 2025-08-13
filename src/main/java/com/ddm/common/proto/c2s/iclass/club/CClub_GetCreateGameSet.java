package com.ddm.common.proto.c2s.iclass.club;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 获取俱乐部游戏设置
 * @author zaf
 *
 */
public class CClub_GetCreateGameSet extends BaseSendMsg {

	public long clubID;//俱乐部ID

    public static CClub_GetCreateGameSet make(long clubID) {
        CClub_GetCreateGameSet ret = new CClub_GetCreateGameSet();
        ret.clubID = clubID;
        return ret;
    }
}