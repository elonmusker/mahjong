package com.ddm.common.proto.c2s.iclass.club;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.club.ClubInvitedInfo;

import java.util.ArrayList;

/**
 * 获取俱乐部邀请链表
 * @author zaf
 *
 */
public class SClub_InvitedList extends BaseSendMsg {

	public ArrayList<ClubInvitedInfo> invitedList;

    public static SClub_InvitedList make(ArrayList<ClubInvitedInfo> invitedList) {
        SClub_InvitedList ret = new SClub_InvitedList();
        ret.invitedList = invitedList;
        return ret;
    }
}