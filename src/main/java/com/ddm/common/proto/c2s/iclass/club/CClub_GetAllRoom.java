package com.ddm.common.proto.c2s.iclass.club;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 获取俱乐部游戏设置
 * @author zaf
 *
 */
public class CClub_GetAllRoom extends BaseSendMsg {

	public long clubID;		//俱乐部ID 等于0获取所有的  大于0获取对应的俱乐部

    public static CClub_GetAllRoom make(long clubID) {
        CClub_GetAllRoom ret = new CClub_GetAllRoom();
        ret.clubID = clubID;
        return ret;
    }
}