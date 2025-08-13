package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class CPlayer_LuckDraw extends BaseSendMsg {
	public int type;//1：查询，2：领取奖励
	public int luckDrawNum;
	public int recordId;//记录ID
    public static CPlayer_LuckDraw make(int type,int luckDrawNum,int recordId) {
    	CPlayer_LuckDraw ret = new CPlayer_LuckDraw();
        ret.type = type;
        ret.luckDrawNum = luckDrawNum;
        ret.recordId = recordId;
        return ret;
    }
}
