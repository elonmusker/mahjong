package com.ddm.common.proto.c2s.iclass.club;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;


public class CClub_KickRoom extends BaseSendMsg {
	public long clubID;		//俱乐部ID
    public String roomKey;
    public int posIndex;


    public static CClub_KickRoom make(long clubID,  String roomKey, int posIndex) {
        CClub_KickRoom ret = new CClub_KickRoom();
        ret.roomKey = roomKey;
        ret.posIndex = posIndex;
        ret.clubID = clubID;
        return ret;
    }
}