package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SServer_Time extends BaseSendMsg {
	
	public int serverTimeSec;//服务器当前时间秒
	public long serverTimeMsec;//服务器当前时间毫秒
	
    public static SServer_Time make(int serverTimeSec, long serverTimeMsec) {
    	SServer_Time ret = new SServer_Time();
        ret.serverTimeSec = serverTimeSec;
        ret.serverTimeMsec = serverTimeMsec;
        return ret;
    

    }
}
