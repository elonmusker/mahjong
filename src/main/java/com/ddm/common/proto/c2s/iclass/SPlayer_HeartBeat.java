package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class SPlayer_HeartBeat extends BaseSendMsg {
	
	public String StrBeatMessage;	//心跳信息
	public Long LongPlayerID;	//玩家ID
	public Long LongBeatTime;		//心跳时间
	public boolean BoolBeatFlag; //心跳标志
	
	public static SPlayer_HeartBeat make(String StrBeatMessage,Long playerID,Long time,boolean beatFlag) {
		SPlayer_HeartBeat ret = new SPlayer_HeartBeat();
    	ret.StrBeatMessage = StrBeatMessage;
    	ret.LongPlayerID = playerID;
    	ret.LongBeatTime = time;
    	ret.BoolBeatFlag = beatFlag;
        return ret;
	}
}
