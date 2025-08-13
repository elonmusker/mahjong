package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class CPlayer_HeartBeatDeatail extends BaseSendMsg{
	
	public String StrbeatMessage;	//心跳信息
	public Long LongPlayerID;	//玩家ID
	public Long LongBeatTime;		//心跳时间
	public boolean BoolBeatFlag; //心跳标志
	
	public static CPlayer_HeartBeatDeatail make(String beatMessage,Long playerID,Long time,boolean beatFlag) {
		CPlayer_HeartBeatDeatail ret = new CPlayer_HeartBeatDeatail();
    	ret.StrbeatMessage = beatMessage;
    	ret.LongPlayerID = playerID;
    	ret.LongBeatTime = time;
    	ret.BoolBeatFlag = beatFlag;
        return ret;
	}
}
