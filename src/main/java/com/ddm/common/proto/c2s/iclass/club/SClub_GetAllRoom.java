package com.ddm.common.proto.c2s.iclass.club;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.club.ClubRoomInfo;

import java.util.ArrayList;

/**
 * 获取俱乐部房间信息
 * @author zaf
 *
 */
public class SClub_GetAllRoom extends BaseSendMsg {


	public ArrayList<ClubRoomInfo> roomList;


    public static SClub_GetAllRoom make(ArrayList<ClubRoomInfo> roomList) {
        SClub_GetAllRoom ret = new SClub_GetAllRoom();
        ret.roomList = roomList;
        return ret;
    }
}