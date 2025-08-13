package com.ddm.common.proto.c2s.iclass.club;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.club.ClubInvitedInfo;

/**
 * 获取俱乐部邀请链表
 * @author zaf
 *
 */
public class SClub_Invited extends BaseSendMsg {

	public ClubInvitedInfo invitedInfo;

    public static SClub_Invited make(ClubInvitedInfo invitedInfo) {
        SClub_Invited ret = new SClub_Invited();
        ret.invitedInfo = invitedInfo;
        return ret;
    }
}