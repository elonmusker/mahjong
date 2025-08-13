package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SPlayer_Voice extends BaseSendMsg {
	public long roomID;
	public int pos;
	public String url;
	
    public static SPlayer_Voice make(long roomID,int pos, String url) {
    	SPlayer_Voice ret = new SPlayer_Voice();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.url = url;
        return ret;
    }
}
