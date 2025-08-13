package com.ddm.common.proto.c2s.iclass.club;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 获取俱乐部游戏设置
 * @author zaf
 *
 */
public class CClub_Create extends BaseSendMsg {

	public String  	clubName;//俱乐部名字
	public int 	roomCardAttention;//俱乐部房卡提醒限度
	public String 		gameTypeList;//俱乐部游戏列表

    public static CClub_Create make(String  clubName,int roomCardAttention,String	gameTypeList) {
        CClub_Create ret = new CClub_Create();
        ret.clubName = clubName;
        ret.roomCardAttention = roomCardAttention;
        ret.gameTypeList = gameTypeList;
        return ret;
    }
}