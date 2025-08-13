package com.ddm.common.proto.c2s.iclass.club;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.club.ClubInfo;

import java.util.ArrayList;

/**
 * 获取俱乐部链表
 * @author zaf
 *
 */
public class SClub_ClubList extends BaseSendMsg {

	public ArrayList<ClubInfo> clubInfoList;

    public static SClub_ClubList make(ArrayList<ClubInfo> clubInfoList) {
        SClub_ClubList ret = new SClub_ClubList();
        ret.clubInfoList = clubInfoList;
        return ret;
    }
}