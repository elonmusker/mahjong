package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.ArrayList;
import java.util.List;


/**
 * 领取抽奖奖励
 * @author Huaxing
 *
 */
public class SPlayer_LuckDrawReceive extends BaseSendMsg {
	public List<Long> recordIdList = new ArrayList<Long>();
	public int loginNum;
	public static SPlayer_LuckDrawReceive make(List<Long> recordIdList,int loginNum) {
		SPlayer_LuckDrawReceive ret = new SPlayer_LuckDrawReceive();
		ret.recordIdList = recordIdList;
		ret.loginNum = loginNum;
        return ret;
	}
	

}
