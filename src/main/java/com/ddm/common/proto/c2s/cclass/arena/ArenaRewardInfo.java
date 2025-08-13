package com.ddm.common.proto.c2s.cclass.arena;

import com.ddm.common.proto.c2s.cclass.email.EMail_Reward;

import java.util.ArrayList;
import java.util.List;

/**
 * 比赛场奖励信息
 * 
 * @author Administrator
 *
 */
public class ArenaRewardInfo {
	private int ranking;
	private List<EMail_Reward> eMailRewards = new ArrayList<EMail_Reward>();

	public int getRanking() {
		return ranking;
	}

	public void setRanking(int ranking) {
		this.ranking = ranking;
	}

	public List<EMail_Reward> geteMailRewards() {
		return eMailRewards;
	}

	public void seteMailRewards(List<EMail_Reward> eMailRewards) {
		this.eMailRewards = eMailRewards;
	}

}
