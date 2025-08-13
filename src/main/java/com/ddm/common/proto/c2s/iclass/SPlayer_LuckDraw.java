package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.LuckDraw;

import java.util.List;

public class SPlayer_LuckDraw extends BaseSendMsg {
	public List<LuckDraw> luckDraws = null;
	public int loginNum;
	public static SPlayer_LuckDraw make(List<LuckDraw> luckDraws) {
		SPlayer_LuckDraw ret = new SPlayer_LuckDraw();
		ret.luckDraws = luckDraws;
        return ret;
	}
	
	public static SPlayer_LuckDraw make(List<LuckDraw> luckDraws,int loginNum) {
		SPlayer_LuckDraw ret = new SPlayer_LuckDraw();
		ret.luckDraws = luckDraws;
		ret.loginNum = loginNum;
        return ret;
	}
}
