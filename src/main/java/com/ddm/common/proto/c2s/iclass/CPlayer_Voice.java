package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class CPlayer_Voice extends BaseSendMsg {
	public long roomID;
	public String key;
	public String url;
	
    public static CPlayer_Voice make(long roomID,String key, String url) {
    	CPlayer_Voice ret = new CPlayer_Voice();
        ret.roomID = roomID;
        ret.key = key;
        ret.url = url;
        return ret;
    }
	
	
}