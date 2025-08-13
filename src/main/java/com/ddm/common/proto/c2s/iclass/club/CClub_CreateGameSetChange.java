package com.ddm.common.proto.c2s.iclass.club;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 获取俱乐部游戏设置
 * @author zaf
 *
 */
public class CClub_CreateGameSetChange extends BaseSendMsg {

	public long  	gameIndex;//俱乐部房间设置唯一值
	public long 	clubID;//俱乐部ID
	public int 		status;//俱乐部房间状态

    public static CClub_CreateGameSetChange make(long 	clubID, long  gameIndex,int	status) {
        CClub_CreateGameSetChange ret = new CClub_CreateGameSetChange();
        ret.gameIndex = gameIndex;
        ret.clubID = clubID;
        ret.status = status;
        return ret;
    }
}