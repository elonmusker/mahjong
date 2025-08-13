package com.ddm.common.proto.c2s.iclass.club;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.club.ClubCreateGameSet;

/**
 * 获取俱乐部游戏设置
 * @author zaf
 *
 */
public class SClub_CreateGameSetChange extends BaseSendMsg {
	public long 	clubID;//俱乐部ID
	public ClubCreateGameSet 		clubCreateGameSet;//俱乐部房间状态
	public boolean isCreate;//是否是创建
	public long   	pid;//谁操作

    public static SClub_CreateGameSetChange make(long 	clubID,long  pid, boolean isCreate,ClubCreateGameSet 	clubCreateGameSet) {
        SClub_CreateGameSetChange ret = new SClub_CreateGameSetChange();
        ret.clubID = clubID;
        ret.clubCreateGameSet = clubCreateGameSet;
        ret.isCreate = isCreate;
        ret.pid = pid;
        return ret;
    }
}