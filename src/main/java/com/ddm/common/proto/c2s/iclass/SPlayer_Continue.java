package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.Player.ShortPlayer;

public class SPlayer_Continue extends BaseSendMsg {
	public long pid =0;
	public ShortPlayer shortPlayer;
	public String roomKey ="";
	public int paymentRoomCardType = 0;
    public static SPlayer_Continue make(long pid,ShortPlayer shortPlayer,String roomKey,int paymentRoomCardType) {
    	SPlayer_Continue ret = new SPlayer_Continue();
    	ret.pid = pid;
    	ret.shortPlayer = shortPlayer;
    	ret.roomKey = roomKey;
    	ret.paymentRoomCardType = paymentRoomCardType;
        return ret;
    }
}
