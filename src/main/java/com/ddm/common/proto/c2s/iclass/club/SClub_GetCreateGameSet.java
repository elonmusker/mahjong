package com.ddm.common.proto.c2s.iclass.club;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.club.ClubCreateGameSet;

import java.util.ArrayList;

/**
 * 获取俱乐部游戏设置
 * @author zaf
 *
 */
public class SClub_GetCreateGameSet extends BaseSendMsg {

	public long clubID;//俱乐部ID
	public ArrayList<ClubCreateGameSet> clubCreateGameSets;

    public static SClub_GetCreateGameSet make(long clubID, ArrayList<ClubCreateGameSet> clubCreateGameSets) {
        SClub_GetCreateGameSet ret = new SClub_GetCreateGameSet();
        ret.clubID = clubID;
        ret.clubCreateGameSets = clubCreateGameSets;
        return ret;
    }
}