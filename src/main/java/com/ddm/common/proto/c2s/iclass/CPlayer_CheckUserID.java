package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 环信语音sdk
 * */
public class CPlayer_CheckUserID extends BaseSendMsg {
	public long playerID; //玩家ID

    public static CPlayer_CheckUserID make(long playerID) {
    	CPlayer_CheckUserID ret = new CPlayer_CheckUserID();
        ret.playerID = playerID;
        return ret;
    }


}