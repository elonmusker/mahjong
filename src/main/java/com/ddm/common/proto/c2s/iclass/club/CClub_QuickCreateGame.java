package com.ddm.common.proto.c2s.iclass.club;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 俱乐部快速开始游戏
 * @author zaf
 *
 */
public class CClub_QuickCreateGame extends BaseSendMsg {

	public long clubID;//俱乐部ID
	public long gameIndex;//快速创建游戏的roomKey


    public static CClub_QuickCreateGame make(long clubID, long gameIndex) {
        CClub_QuickCreateGame ret = new CClub_QuickCreateGame();
        ret.clubID = clubID;
        ret.gameIndex = gameIndex;
        return ret;
    }
}