package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.Player.ShortPlayer;

/**
 * 环信语音sdk
 * */
public class SPlayer_CheckUserID extends BaseSendMsg {
	public boolean   isFindPlayer;//是否找到玩家
	public ShortPlayer playerInfo; //玩家ID

    public static SPlayer_CheckUserID make(boolean  isFindPlayer,ShortPlayer playerInfo) {
    	SPlayer_CheckUserID ret = new SPlayer_CheckUserID();
        ret.playerInfo = playerInfo;
        ret.isFindPlayer = isFindPlayer;
        return ret;
    }


}