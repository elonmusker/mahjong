package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class CPlayer_Trusteeship extends BaseSendMsg{
    public long roomID;
    public long pid;
	public boolean trusteeship;
	public String key;
    public static CPlayer_Trusteeship make(long roomID,long pid, boolean trusteeship,String key) {
    	CPlayer_Trusteeship ret = new CPlayer_Trusteeship();
        ret.roomID = roomID;
        ret.pid = pid;
        ret.trusteeship = trusteeship;
        ret.key = key;
        return ret;
    }
}
