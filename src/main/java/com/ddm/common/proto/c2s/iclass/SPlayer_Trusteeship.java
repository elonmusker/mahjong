package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 返回托管信息
 * @author Huaxing
 *
 */
public class SPlayer_Trusteeship extends BaseSendMsg {
    public long roomID;
    public long pid;
    public int pos;
	public boolean trusteeship;
	
    public static SPlayer_Trusteeship make(long roomID,long pid, int pos,boolean trusteeship) {
    	SPlayer_Trusteeship ret = new SPlayer_Trusteeship();
        ret.roomID = roomID;
        ret.pid = pid;
        ret.pos = pos;
        ret.trusteeship = trusteeship;
        return ret;
    

    }
}
