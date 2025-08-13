package com.ddm.common.proto.c2s.iclass.club;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.club.ClubPlayerInfo;

/**
 * 获取俱乐部玩家信息状态改变
 * @author zaf
 *
 */
public class SClub_PlayerInfoChange extends BaseSendMsg {

	public long clubID;//俱乐部ID
	public ClubPlayerInfo clubPlayerInfo;
	public String clubName;//俱乐部名称

    public static SClub_PlayerInfoChange make(long clubID,String clubName,ClubPlayerInfo clubPlayerInfo) {
        SClub_PlayerInfoChange ret = new SClub_PlayerInfoChange();
        ret.clubID = clubID;
        ret.clubPlayerInfo = clubPlayerInfo;
        ret.clubName = clubName;
        return ret;
    }
}