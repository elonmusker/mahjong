package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.RefererReceiveList;

import java.util.ArrayList;
import java.util.List;

/**
 * 玩家推广
 * @author Huaxing
 *
 */
public class SPlayer_Referer extends BaseSendMsg {
	public long pid;
	public int refererReceiveCount = 0;
	public int todayRewardNum; //今日奖励
	public List<RefererReceiveList> refererReceives = new ArrayList<RefererReceiveList>();
	public List<Integer> refererCumulatives = new ArrayList<Integer>();

	public static SPlayer_Referer make(long pid,int refererReceiveCount,int todayRewardNum,List<RefererReceiveList> refererReceives,List<Integer> refererCumulatives) {
		SPlayer_Referer ret = new SPlayer_Referer();
		ret.pid = pid;
		ret.refererReceiveCount = refererReceiveCount;
		ret.todayRewardNum =todayRewardNum;
		ret.refererReceives = refererReceives;
		ret.refererCumulatives = refererCumulatives;
        return ret;
	}

}
